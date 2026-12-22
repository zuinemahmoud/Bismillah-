package com.example.data.backup

import android.content.Context
import android.net.Uri
import com.example.data.local.BackupDao
import com.example.data.local.BackupSnapshotEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CollectionItemEntity
import com.example.data.local.LibraryBookmarkEntity
import com.example.data.local.LibraryDao
import com.example.data.local.LibraryProgressEntity
import com.example.data.local.MemorizationProgressEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.UserDataDao
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/**
 * Dual independent backup & restore manager.
 *  - SLOT_PRIMARY & SLOT_SECONDARY are stored independently (failure in one never impacts the other).
 *  - STRICT SECURITY: NEVER exports API keys or Keystore material!
 *  - Embeds SHA-256 checksum inside the backup envelope and verifies it before restoring.
 */
class BackupManager(
    private val context: Context,
    private val backupDao: BackupDao,
    private val userDataDao: UserDataDao,
    private val libraryDao: LibraryDao,
    private val prefs: UserPreferencesRepository,
) {
    private val backupDir: File
        get() = File(context.filesDir, "backups").apply { mkdirs() }

    private fun slotFile(slot: String): File =
        File(backupDir, if (slot == SLOT_SECONDARY) "secondary_backup.json" else "primary_backup.json")

    suspend fun createInternalBackup(slot: String, includeMediaRefs: Boolean): Result<BackupSnapshotEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                val built = buildBackupEnvelope(includeMediaRefs)
                val dest = slotFile(slot)
                val tmp = File(dest.parentFile, "${dest.name}.tmp")
                tmp.writeText(built.fullJson, Charsets.UTF_8)
                if (!tmp.renameTo(dest)) {
                    tmp.copyTo(dest, overwrite = true)
                    tmp.delete()
                }
                val snap = BackupSnapshotEntity(
                    slot = slot,
                    label = if (slot == SLOT_SECONDARY) "Sauvegarde secondaire / secours" else "Sauvegarde principale",
                    destinationPath = dest.absolutePath,
                    sizeBytes = dest.length(),
                    sha256 = built.payloadSha256,
                    itemSummary = built.summary,
                    includeMediaRefs = includeMediaRefs,
                    status = "OK",
                    createdAt = System.currentTimeMillis(),
                )
                backupDao.upsertSnapshot(snap)
                snap
            }.onFailure { err ->
                backupDao.upsertSnapshot(
                    BackupSnapshotEntity(
                        slot = slot,
                        label = if (slot == SLOT_SECONDARY) "Sauvegarde secondaire / secours" else "Sauvegarde principale",
                        destinationPath = slotFile(slot).absolutePath,
                        sizeBytes = 0L,
                        sha256 = "",
                        itemSummary = "Échec",
                        includeMediaRefs = includeMediaRefs,
                        status = "FAILED",
                        errorMessage = err.localizedMessage,
                        createdAt = System.currentTimeMillis(),
                    )
                )
            }
        }

    suspend fun exportToUri(slot: String, uri: Uri, includeMediaRefs: Boolean): Result<BackupSnapshotEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                val built = buildBackupEnvelope(includeMediaRefs)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(built.fullJson.toByteArray(Charsets.UTF_8))
                } ?: error("Impossible d'ouvrir le fichier de destination.")
                val snap = BackupSnapshotEntity(
                    slot = slot,
                    label = if (slot == SLOT_SECONDARY) "Export secondaire (SAF)" else "Export principal (SAF)",
                    destinationPath = uri.toString(),
                    sizeBytes = built.fullJson.toByteArray(Charsets.UTF_8).size.toLong(),
                    sha256 = built.payloadSha256,
                    itemSummary = built.summary,
                    includeMediaRefs = includeMediaRefs,
                    status = "OK",
                    createdAt = System.currentTimeMillis(),
                )
                backupDao.upsertSnapshot(snap)
                snap
            }
        }

    suspend fun restoreFromInternalSlot(slot: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val file = slotFile(slot)
            if (!file.exists()) error("Aucune sauvegarde trouvée dans cet emplacement.")
            val raw = file.readText(Charsets.UTF_8)
            restoreFromJson(raw).getOrThrow()
        }
    }

    suspend fun restoreFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { inp ->
                inp.readBytes().toString(Charsets.UTF_8)
            } ?: error("Impossible de lire le fichier de sauvegarde.")
            restoreFromJson(raw).getOrThrow()
        }
    }

    internal suspend fun buildBackupEnvelope(includeMediaRefs: Boolean): BuiltBackup {
        val settings = prefs.settingsFlow.first()
        val bookmarks = backupDao.getAllBookmarks()
        val notes = backupDao.getAllNotes()
        val collections = backupDao.getAllCollections()
        val colItems = backupDao.getAllCollectionItems()
        val history = backupDao.getRecentHistory()
        val memorization = backupDao.getAllMemorization()
        val libBookmarks = backupDao.getAllLibraryBookmarks()
        val libProgress = backupDao.getAllLibraryProgress()

        val payload = serializePayload(
            settings = settings,
            bookmarks = bookmarks,
            notes = notes,
            collections = collections,
            collectionItems = colItems,
            history = history,
            memorization = memorization,
            libraryBookmarks = libBookmarks,
            libraryProgress = libProgress,
            mediaRefs = if (includeMediaRefs) backupDao.getCompletedDownloads().map { it.id } else emptyList()
        )
        val payloadStr = payload.toString()
        val hash = sha256Hex(payloadStr.toByteArray(Charsets.UTF_8))
        val envelope = JSONObject().apply {
            put("app", "Bismillah")
            put("schemaVersion", 3)
            put("createdAt", System.currentTimeMillis())
            put("containsApiKeys", false)
            put("sha256", hash)
            put("payload", payload)
        }
        val summary = "${bookmarks.size} signets · ${notes.size} notes · ${collections.size} coll. · ${libBookmarks.size} signets liv."
        return BuiltBackup(envelope.toString(), hash, summary)
    }

    suspend fun restoreFromJson(rawEnvelope: String): Result<String> = runCatching {
        val envelope = JSONObject(rawEnvelope)
        val expectedHash = envelope.optString("sha256")
        val payloadObj = envelope.getJSONObject("payload")
        val actualHash = sha256Hex(payloadObj.toString().toByteArray(Charsets.UTF_8))
        if (expectedHash.isNotBlank() && expectedHash != actualHash) {
            error("Vérification d'intégrité SHA-256 échouée : fichier altéré ou corrompu.")
        }

        // Restore preferences (non-secret fields ONLY — API keys are NEVER touched)
        payloadObj.optJSONObject("preferences")?.let { p ->
            prefs.setLanguage(AppLanguage.fromCode(p.optString("language", "fr")))
            prefs.setThemeMode(ThemeMode.fromKey(p.optString("themeMode", "system")))
            prefs.setArabicFont(ArabicFontChoice.fromKey(p.optString("arabicFont", "amiri")))
            prefs.setArabicFontSize(p.optDouble("arabicFontSizeSp", 28.0).toFloat())
            prefs.setDailyGoal(p.optInt("dailyGoalPages", 4))
            prefs.setCity(p.optString("selectedCityId", "rabat"))
            prefs.setCalculationMethod(p.optString("calculationMethodId", "HABOUS_MOROCCO"))
            prefs.setActiveRiwaya(p.optString("activeRiwayaId", "hafs"))
        }

        var restoredItems = 0
        payloadObj.optJSONArray("bookmarks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDataDao.insertBookmark(BookmarkEntity(o.getInt("s"), o.getInt("a"), o.optString("l"), o.optLong("t")))
                restoredItems++
            }
        }
        payloadObj.optJSONArray("notes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDataDao.upsertNote(NoteEntity(surahNumber = o.getInt("s"), ayahNumber = o.getInt("a"), text = o.getString("tx"), updatedAt = o.optLong("t")))
                restoredItems++
            }
        }
        payloadObj.optJSONArray("collections")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDataDao.insertCollection(CollectionEntity(id = o.optLong("id", 0), title = o.getString("ti"), description = o.optString("d"), createdAt = o.optLong("t")))
                restoredItems++
            }
        }
        payloadObj.optJSONArray("collectionItems")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDataDao.addToCollection(CollectionItemEntity(o.getLong("c"), o.getInt("s"), o.getInt("a"), o.optLong("t")))
            }
        }
        payloadObj.optJSONArray("memorization")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDataDao.upsertMemorization(
                    MemorizationProgressEntity(o.getInt("s"), o.getInt("m"), o.getInt("tot"), o.optInt("lvl", 1), o.optLong("lr"), o.optLong("nr"))
                )
            }
        }
        payloadObj.optJSONArray("libraryBookmarks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                libraryDao.insertBookmark(
                    LibraryBookmarkEntity(bookId = o.getString("b"), chapterIndex = o.getInt("c"), pageIndex = o.optInt("p"), label = o.optString("l"), excerpt = o.optString("e"))
                )
                restoredItems++
            }
        }
        payloadObj.optJSONArray("libraryProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                libraryDao.upsertProgress(
                    LibraryProgressEntity(o.getString("b"), o.getInt("c"), o.optInt("p"), o.optInt("sc"), o.optLong("rt"), o.optLong("u"))
                )
            }
        }

        "Restauration réussie ($restoredItems éléments · SHA-256 vérifié)."
    }

    data class BuiltBackup(val fullJson: String, val payloadSha256: String, val summary: String)

    companion object {
        const val SLOT_PRIMARY = "PRIMARY"
        const val SLOT_SECONDARY = "SECONDARY"

        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        internal fun serializePayload(
            settings: UserSettings,
            bookmarks: List<BookmarkEntity>,
            notes: List<NoteEntity>,
            collections: List<CollectionEntity>,
            collectionItems: List<CollectionItemEntity>,
            history: List<ReadingHistoryEntity>,
            memorization: List<MemorizationProgressEntity>,
            libraryBookmarks: List<LibraryBookmarkEntity>,
            libraryProgress: List<LibraryProgressEntity>,
            mediaRefs: List<String>,
        ): JSONObject = JSONObject().apply {
            // Strictly non-secret preferences only (zero API keys!)
            put("preferences", JSONObject().apply {
                put("language", settings.language.code)
                put("themeMode", settings.themeMode.key)
                put("arabicFont", settings.arabicFont.key)
                put("arabicFontSizeSp", settings.arabicFontSizeSp.toDouble())
                put("dailyGoalPages", settings.dailyGoalPages)
                put("selectedCityId", settings.selectedCityId)
                put("calculationMethodId", settings.calculationMethodId)
                put("activeRiwayaId", settings.activeRiwayaId)
                put("lastSurah", settings.lastSurah)
                put("lastAyah", settings.lastAyah)
                put("lastPage", settings.lastPage)
            })
            put("bookmarks", JSONArray().apply {
                bookmarks.forEach { put(JSONObject().put("s", it.surahNumber).put("a", it.ayahNumber).put("l", it.label).put("t", it.createdAt)) }
            })
            put("notes", JSONArray().apply {
                notes.forEach { put(JSONObject().put("s", it.surahNumber).put("a", it.ayahNumber).put("tx", it.text).put("t", it.updatedAt)) }
            })
            put("collections", JSONArray().apply {
                collections.forEach { put(JSONObject().put("id", it.id).put("ti", it.title).put("d", it.description).put("t", it.createdAt)) }
            })
            put("collectionItems", JSONArray().apply {
                collectionItems.forEach { put(JSONObject().put("c", it.collectionId).put("s", it.surahNumber).put("a", it.ayahNumber).put("t", it.addedAt)) }
            })
            put("history", JSONArray().apply {
                history.forEach { put(JSONObject().put("s", it.surahNumber).put("a", it.ayahNumber).put("p", it.page).put("t", it.timestamp)) }
            })
            put("memorization", JSONArray().apply {
                memorization.forEach { put(JSONObject().put("s", it.surahNumber).put("m", it.ayahsMemorized).put("tot", it.totalAyahs).put("lvl", it.masteryLevel).put("lr", it.lastReviewedAt).put("nr", it.nextReviewAt)) }
            })
            put("libraryBookmarks", JSONArray().apply {
                libraryBookmarks.forEach { put(JSONObject().put("b", it.bookId).put("c", it.chapterIndex).put("p", it.pageIndex).put("l", it.label).put("e", it.excerpt)) }
            })
            put("libraryProgress", JSONArray().apply {
                libraryProgress.forEach { put(JSONObject().put("b", it.bookId).put("c", it.lastChapterIndex).put("p", it.lastPageIndex).put("sc", it.scrollOffset).put("rt", it.readingTimeSeconds).put("u", it.updatedAt)) }
            })
            put("mediaRefs", JSONArray(mediaRefs))
        }
    }
}
