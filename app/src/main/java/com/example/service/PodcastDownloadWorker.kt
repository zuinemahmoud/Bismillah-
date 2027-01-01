package com.example.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.local.RafiqDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.PodcastRssParser
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Reliable WorkManager downloader for offline Podcast & Islamic Story audio episodes.
 * Supports Wi-Fi-only constraint, HTTP Range resume, atomic .part file swap,
 * duplicate protection (ExistingWorkPolicy.KEEP), and size verification.
 */
class PodcastDownloadWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    private val podcastDao = RafiqDatabase.getInstance(appContext).podcastDao()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val lang = runCatching {
            UserPreferencesRepository(applicationContext).settingsFlow.first().language
        }.getOrDefault(AppLanguage.AR)
        val episodeId = inputData.getString(KEY_EPISODE_ID) ?: return@withContext Result.failure()
        val episode = podcastDao.getEpisode(episodeId) ?: return@withContext Result.failure()

        if (PodcastRssParser.validateHttpsAudioOrFeedUrl(episode.audioUrl).isFailure) {
            podcastDao.updateDownloadState(
                episodeId, false, null, 0L, "ERROR", 0,
                pickLang(
                    lang,
                    "رابط الصوت غير آمن (يتطلب اتصالاً مشفّراً).",
                    "URL audio non sécurisée (HTTPS requis)",
                    "Insecure audio URL (HTTPS required)",
                    "URL de audio no segura (se requiere HTTPS)",
                )
            )
            return@withContext Result.failure()
        }

        val dir = File(applicationContext.filesDir, "podcasts").apply { mkdirs() }
        val finalFile = File(dir, "$episodeId.mp3")
        val partFile = File(dir, "$episodeId.mp3.part")

        // Duplicate protection: if final file is already intact, mark complete immediately
        if (finalFile.exists() && finalFile.length() > 16_384L) {
            podcastDao.updateDownloadState(
                episodeId, true, finalFile.absolutePath, finalFile.length(), "COMPLETED", 100, null
            )
            return@withContext Result.success()
        }

        val hasSpace = runCatching {
            android.os.StatFs(dir.absolutePath).availableBytes >= 24L * 1024L * 1024L
        }.getOrDefault(true)
        if (!hasSpace) {
            podcastDao.updateDownloadState(
                episodeId, false, null, 0L, "ERROR", 0,
                pickLang(
                    lang,
                    "المساحة التخزينية غير كافية.",
                    "Espace de stockage insuffisant",
                    "Insufficient storage space",
                    "Espacio de almacenamiento insuficiente",
                )
            )
            return@withContext Result.failure()
        }

        var existingBytes = if (partFile.exists()) partFile.length() else 0L
        podcastDao.updateDownloadState(episodeId, false, null, existingBytes, "DOWNLOADING", 0, null)

        var conn: HttpURLConnection? = null
        try {
            var currentUrl = episode.audioUrl
            var activeConn: HttpURLConnection? = null
            for (hop in 0..5) {
                val c = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 20_000
                    readTimeout = 30_000
                    setRequestProperty("User-Agent", "Bismillah-Android/1.0")
                    if (existingBytes > 0L) {
                        setRequestProperty("Range", "bytes=$existingBytes-")
                    }
                }
                val rc = c.responseCode
                if (rc in 300..399) {
                    val loc = c.getHeaderField("Location")?.trim().orEmpty()
                    c.disconnect()
                    if (loc.isBlank()) {
                        podcastDao.updateDownloadState(
                            episodeId, false, null, existingBytes, "ERROR", 0,
                            pickLang(
                                lang,
                                "إعادة توجيه غير صالحة ($rc).",
                                "Redirection HTTP invalide ($rc)",
                                "Invalid HTTP redirect ($rc)",
                                "Redirección HTTP inválida ($rc)",
                            )
                        )
                        return@withContext Result.failure()
                    }
                    val resolved = java.net.URI(currentUrl).resolve(loc).toString()
                    if (PodcastRssParser.validateHttpsAudioOrFeedUrl(resolved).isFailure) {
                        podcastDao.updateDownloadState(
                            episodeId, false, null, existingBytes, "ERROR", 0,
                            pickLang(
                                lang,
                                "تم رفض إعادة توجيه غير آمنة.",
                                "Redirection non sécurisée refusée (HTTPS requis)",
                                "Insecure redirect rejected (HTTPS required)",
                                "Redirección no segura rechazada (se requiere HTTPS)",
                            )
                        )
                        return@withContext Result.failure()
                    }
                    currentUrl = resolved
                    continue
                }
                activeConn = c
                break
            }
            conn = activeConn ?: run {
                podcastDao.updateDownloadState(
                    episodeId, false, null, existingBytes, "ERROR", 0,
                    pickLang(
                        lang,
                        "عدد كبير جداً من عمليات إعادة التوجيه.",
                        "Trop de redirections HTTP",
                        "Too many HTTP redirects",
                        "Demasiadas redirecciones HTTP",
                    )
                )
                return@withContext Result.failure()
            }
            val code = conn.responseCode
            val contentRange = conn.getHeaderField("Content-Range").orEmpty()
            val append = code == HttpURLConnection.HTTP_PARTIAL &&
                existingBytes > 0L &&
                contentRange.startsWith("bytes $existingBytes-")
            if (code !in listOf(HttpURLConnection.HTTP_OK, HttpURLConnection.HTTP_PARTIAL)) {
                podcastDao.updateDownloadState(
                    episodeId, false, null, existingBytes, "ERROR", 0,
                    pickLang(
                        lang,
                        "خطأ من الخادم ($code).",
                        "Erreur serveur HTTP $code",
                        "Server error HTTP $code",
                        "Error del servidor HTTP $code",
                    )
                )
                return@withContext Result.retry()
            }
            if (!append) existingBytes = 0L

            val contentLen = conn.contentLengthLong.coerceAtLeast(-1L)
            val totalExpected = if (contentLen > 0L) existingBytes + contentLen else -1L
            var downloaded = existingBytes
            var lastReportedPct = -1

            conn.inputStream.use { input ->
                FileOutputStream(partFile, append).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        if (isStopped) {
                            podcastDao.updateDownloadState(
                                episodeId, false, null, downloaded, "PAUSED",
                                if (totalExpected > 0L) ((downloaded * 100L) / totalExpected).toInt().coerceIn(0, 99) else 0,
                                pickLang(lang, "التنزيل متوقف مؤقتاً", "Téléchargement en pause", "Download paused", "Descarga en pausa")
                            )
                            return@withContext Result.failure()
                        }
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalExpected > 0L) {
                            val pct = ((downloaded * 100L) / totalExpected).toInt().coerceIn(0, 99)
                            if (pct >= lastReportedPct + 5) {
                                lastReportedPct = pct
                                podcastDao.updateDownloadState(episodeId, false, null, downloaded, "DOWNLOADING", pct, null)
                            }
                        }
                    }
                    output.flush()
                }
            }

            if (downloaded < 4_096L) {
                partFile.delete()
                podcastDao.updateDownloadState(
                    episodeId, false, null, 0L, "ERROR", 0,
                    pickLang(
                        lang,
                        "ملف الصوت المنزَّل غير صالح أو فارغ.",
                        "Fichier audio téléchargé invalide ou vide",
                        "Downloaded audio file is invalid or empty",
                        "El archivo de audio descargado no es válido o está vacío",
                    )
                )
                return@withContext Result.failure()
            }
            if (finalFile.exists()) finalFile.delete()
            if (!partFile.renameTo(finalFile)) {
                podcastDao.updateDownloadState(
                    episodeId, false, null, downloaded, "ERROR", 0,
                    pickLang(
                        lang,
                        "تعذّر حفظ الملف محلياً.",
                        "Impossible de finaliser le fichier local",
                        "Could not finalize local file",
                        "No se pudo guardar el archivo local",
                    )
                )
                return@withContext Result.failure()
            }

            podcastDao.updateDownloadState(
                episodeId, true, finalFile.absolutePath, finalFile.length(), "COMPLETED", 100, null
            )
            Result.success()
        } catch (e: Exception) {
            podcastDao.updateDownloadState(
                episodeId, false, null, partFile.takeIf { it.exists() }?.length() ?: 0L,
                "PAUSED", 0,
                e.localizedMessage ?: pickLang(
                    lang,
                    "انقطع الاتصال بالشبكة.",
                    "Interruption réseau",
                    "Network interrupted",
                    "Interrupción de red",
                )
            )
            Result.retry()
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        const val KEY_EPISODE_ID = "episode_id"

        fun uniqueWorkName(episodeId: String) = "podcast_dl_$episodeId"

        fun enqueue(context: Context, episodeId: String, wifiOnly: Boolean) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
                .build()
            val req = OneTimeWorkRequestBuilder<PodcastDownloadWorker>()
                .setConstraints(constraints)
                .setInputData(workDataOf(KEY_EPISODE_ID to episodeId))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                uniqueWorkName(episodeId),
                ExistingWorkPolicy.KEEP,
                req
            )
        }

        fun cancel(context: Context, episodeId: String) {
            WorkManager.getInstance(context).cancelUniqueWork(uniqueWorkName(episodeId))
        }
    }
}
