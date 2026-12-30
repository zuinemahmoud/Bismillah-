package com.example.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.BackupDao
import com.example.data.local.BackupSnapshotEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CollectionItemEntity
import com.example.data.local.KhatmaPageEntity
import com.example.data.local.LibraryBookmarkEntity
import com.example.data.local.LibraryDao
import com.example.data.local.LibraryProgressEntity
import com.example.data.local.MemorizationProgressEntity
import com.example.data.local.NoteEntity
import com.example.data.local.RafiqDatabase
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.UserDataDao
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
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
 *  - Enforces mandatory 64-hex SHA-256 verification before any state or database mutation.
 *  - Executes all Room clears & inserts atomically inside db.withTransaction { ... },
 *    remaps Collection IDs cleanly, deduplicates rows, and restores history + Khatma pages + preferences.
 */
class BackupManager(
    private val context: Context,
    private val db: RafiqDatabase,
    private val backupDao: BackupDao,
    private val userDataDao: UserDataDao,
    private val libraryDao: LibraryDao,
    private val prefs: UserPreferencesRepository,
) {
    data class BackupPreview(
        val app: String,
        val schemaVersion: Int,
        val createdAt: Long,
        val sha256: String,
        val summary: String,
        val rawEnvelope: String,
        val sourceLabel: String,
    )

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

    suspend fun inspectInternalSlot(slot: String): Result<BackupPreview> = withContext(Dispatchers.IO) {
        runCatching {
            val file = slotFile(slot)
            if (!file.exists()) error("Aucune sauvegarde trouvée dans cet emplacement.")
            val raw = file.readText(Charsets.UTF_8)
            val label = if (slot == SLOT_SECONDARY) "Sauvegarde secondaire / secours" else "Sauvegarde principale"
            parseAndValidateEnvelope(raw, label).preview
        }
    }

    suspend fun inspectUri(uri: Uri): Result<BackupPreview> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = readLimitedText(uri)
            parseAndValidateEnvelope(raw, "Fichier importé (SAF)").preview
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
            val raw = readLimitedText(uri)
            restoreFromJson(raw).getOrThrow()
        }
    }

    private fun readLimitedText(uri: Uri): String {
        val inp = context.contentResolver.openInputStream(uri)
            ?: error("Impossible de lire le fichier de sauvegarde.")
        inp.use { stream ->
            val buf = ByteArray(16 * 1024)
            val out = java.io.ByteArrayOutputStream()
            var total = 0L
            var read: Int
            while (stream.read(buf).also { read = it } != -1) {
                total += read
                if (total > MAX_BACKUP_FILE_BYTES) {
                    error("Fichier de sauvegarde trop volumineux (> 20 Mo).")
                }
                out.write(buf, 0, read)
            }
            return out.toString(Charsets.UTF_8.name())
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
        val khatmaPages = backupDao.getAllKhatmaPages()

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
            mediaRefs = if (includeMediaRefs) backupDao.getCompletedDownloads().map { it.id } else emptyList(),
            khatmaPages = khatmaPages,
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
        val summary = "${bookmarks.size} signets · ${notes.size} notes · ${collections.size} coll. · ${khatmaPages.size} p. Khatma · ${libBookmarks.size} signets liv."
        return BuiltBackup(envelope.toString(), hash, summary)
    }

    private data class ValidatedEnvelope(
        val payloadObj: JSONObject,
        val preview: BackupPreview,
    )

    private fun parseAndValidateEnvelope(rawEnvelope: String, sourceLabel: String): ValidatedEnvelope {
        val envelope = JSONObject(rawEnvelope)
        val appName = envelope.optString("app")
        if (appName != "Bismillah" && appName != "RafiqIslam") {
            error("Sauvegarde incompatible : application non reconnue ($appName).")
        }
        val schemaVer = envelope.optInt("schemaVersion", 0)
        if (schemaVer !in 1..3) {
            error("Version de schéma non prise en charge : $schemaVer.")
        }
        val expectedHash = envelope.optString("sha256").trim()
        if (!SHA256_REGEX.matches(expectedHash)) {
            error("Empreinte SHA-256 absente ou invalide : restauration refusée par sécurité.")
        }
        val payloadObj = envelope.getJSONObject("payload")
        val actualHash = sha256Hex(payloadObj.toString().toByteArray(Charsets.UTF_8))
        if (!expectedHash.equals(actualHash, ignoreCase = true)) {
            error("Vérification d'intégrité SHA-256 échouée : fichier altéré ou corrompu.")
        }

        val bmCount = payloadObj.optJSONArray("bookmarks")?.length() ?: 0
        val noteCount = payloadObj.optJSONArray("notes")?.length() ?: 0
        val colCount = payloadObj.optJSONArray("collections")?.length() ?: 0
        val khCount = payloadObj.optJSONArray("khatmaPages")?.length() ?: 0
        val libBmCount = payloadObj.optJSONArray("libraryBookmarks")?.length() ?: 0
        val mediaCount = payloadObj.optJSONArray("mediaRefs")?.length() ?: 0
        val summary = "$bmCount signets · $noteCount notes · $colCount coll. · $khCount p. Khatma · $libBmCount liv." +
            if (mediaCount > 0) " · $mediaCount réf. médias" else ""

        return ValidatedEnvelope(
            payloadObj = payloadObj,
            preview = BackupPreview(
                app = appName,
                schemaVersion = schemaVer,
                createdAt = envelope.optLong("createdAt", 0L),
                sha256 = actualHash,
                summary = summary,
                rawEnvelope = rawEnvelope,
                sourceLabel = sourceLabel,
            )
        )
    }

    suspend fun restoreFromJson(rawEnvelope: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val validated = parseAndValidateEnvelope(rawEnvelope, "JSON")
            val payloadObj = validated.payloadObj

            // Stage & parse ALL records in memory first so malformed JSON fails BEFORE any DB or prefs mutation
            val bookmarks = buildList {
                payloadObj.optJSONArray("bookmarks")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(BookmarkEntity(o.getInt("s"), o.getInt("a"), o.optString("l"), o.optLong("t")))
                    }
                }
            }

            val notes = buildList {
                val seen = HashSet<String>()
                payloadObj.optJSONArray("notes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val s = o.getInt("s")
                        val a = o.getInt("a")
                        val tx = o.getString("tx")
                        if (seen.add("$s|$a|$tx")) {
                            add(NoteEntity(surahNumber = s, ayahNumber = a, text = tx, updatedAt = o.optLong("t")))
                        }
                    }
                }
            }

            data class RawCollection(val oldId: Long, val title: String, val description: String, val createdAt: Long)
            val collections = buildList {
                payloadObj.optJSONArray("collections")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(RawCollection(o.optLong("id", 0L), o.getString("ti"), o.optString("d"), o.optLong("t")))
                    }
                }
            }

            val collectionItemsRaw = buildList {
                payloadObj.optJSONArray("collectionItems")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(CollectionItemEntity(o.getLong("c"), o.getInt("s"), o.getInt("a"), o.optLong("t")))
                    }
                }
            }

            val history = buildList {
                payloadObj.optJSONArray("history")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(ReadingHistoryEntity(surahNumber = o.getInt("s"), ayahNumber = o.getInt("a"), page = o.optInt("p", 1), timestamp = o.optLong("t")))
                    }
                }
            }

            val khatmaPages = buildList {
                payloadObj.optJSONArray("khatmaPages")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val page = o.getInt("p").coerceIn(1, 604)
                        add(KhatmaPageEntity(page = page, cycleNumber = o.optInt("c", 1), firstReadAt = o.optLong("fr"), lastReadAt = o.optLong("lr")))
                    }
                }
            }

            val memorization = buildList {
                payloadObj.optJSONArray("memorization")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(MemorizationProgressEntity(o.getInt("s"), o.getInt("m"), o.getInt("tot"), o.optInt("lvl", 1), o.optLong("lr"), o.optLong("nr")))
                    }
                }
            }

            val libraryBookmarks = buildList {
                val seen = HashSet<String>()
                payloadObj.optJSONArray("libraryBookmarks")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val b = o.getString("b")
                        val c = o.getInt("c")
                        val p = o.optInt("p")
                        val l = o.optString("l")
                        if (seen.add("$b|$c|$p|$l")) {
                            add(LibraryBookmarkEntity(bookId = b, chapterIndex = c, pageIndex = p, label = l, excerpt = o.optString("e")))
                        }
                    }
                }
            }

            val libraryProgress = buildList {
                payloadObj.optJSONArray("libraryProgress")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(LibraryProgressEntity(o.getString("b"), o.getInt("c"), o.optInt("p"), o.optInt("sc"), o.optLong("rt"), o.optLong("u")))
                    }
                }
            }

            val mediaRefs = buildList {
                payloadObj.optJSONArray("mediaRefs")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i).trim()
                        if (id.isNotBlank()) add(id)
                    }
                }
            }

            val prefObj = payloadObj.optJSONObject("preferences")
            var restoredItems = 0

            // Execute all Room clears + inserts atomically in a single transaction
            db.withTransaction {
                userDataDao.clearCollectionItems()
                userDataDao.clearCollections()
                userDataDao.clearBookmarks()
                userDataDao.clearNotes()
                userDataDao.clearHistory()
                libraryDao.clearAllBookmarks()
                if (khatmaPages.isNotEmpty()) {
                    db.khatmaDao().clearAll()
                }

                bookmarks.forEach {
                    userDataDao.insertBookmark(it)
                    restoredItems++
                }
                notes.forEach {
                    userDataDao.upsertNote(it)
                    restoredItems++
                }

                // Remap old exported collection IDs to newly assigned Room IDs
                val idMap = HashMap<Long, Long>(collections.size)
                collections.forEach { rawCol ->
                    val newId = userDataDao.insertCollection(
                        CollectionEntity(
                            id = 0L,
                            title = rawCol.title,
                            description = rawCol.description,
                            createdAt = rawCol.createdAt,
                        )
                    )
                    if (rawCol.oldId > 0L) idMap[rawCol.oldId] = newId
                    restoredItems++
                }

                collectionItemsRaw.forEach { item ->
                    val mappedColId = idMap[item.collectionId] ?: return@forEach
                    userDataDao.addToCollection(item.copy(collectionId = mappedColId))
                    restoredItems++
                }

                history.forEach {
                    userDataDao.addHistory(it)
                    restoredItems++
                }

                khatmaPages.forEach {
                    db.khatmaDao().upsertPage(it)
                    restoredItems++
                }

                memorization.forEach {
                    userDataDao.upsertMemorization(it)
                    restoredItems++
                }

                libraryBookmarks.forEach {
                    libraryDao.insertBookmark(it)
                    restoredItems++
                }

                libraryProgress.forEach {
                    libraryDao.upsertProgress(it)
                    restoredItems++
                }
            }

            // Apply non-secret preferences AFTER transaction succeeds (API keys are NEVER touched)
            prefObj?.let { prefs.restoreBackupPreferences(it) }

            val mediaSuffix = if (mediaRefs.isNotEmpty()) {
                val installedIds = backupDao.getCompletedDownloads().map { it.id }.toSet()
                val present = mediaRefs.count { it in installedIds }
                val missing = mediaRefs.size - present
                if (missing > 0) " · $present/${mediaRefs.size} médias déjà présents ($missing à retélécharger)"
                else " · $present/${mediaRefs.size} médias vérifiés"
            } else ""

            "Restauration réussie ($restoredItems éléments · SHA-256 vérifié$mediaSuffix)."
        }
    }

    data class BuiltBackup(val fullJson: String, val payloadSha256: String, val summary: String)

    companion object {
        const val SLOT_PRIMARY = "PRIMARY"
        const val SLOT_SECONDARY = "SECONDARY"
        private const val MAX_BACKUP_FILE_BYTES = 20L * 1024L * 1024L
        private val SHA256_REGEX = Regex("^[a-fA-F0-9]{64}$")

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
            khatmaPages: List<KhatmaPageEntity> = emptyList(),
        ): JSONObject = JSONObject().apply {
            // Strictly non-secret preferences only (zero API keys!)
            put("preferences", JSONObject().apply {
                put("language", settings.language.code)
                put("themeMode", settings.themeMode.key)
                put("themePalette", settings.themePalette.key)
                put("highContrast", settings.highContrast)
                put("nightComfortWarmth", settings.nightComfortWarmth)
                put("mushafModeEnabled", settings.mushafModeEnabled)
                put("asrJuristic", settings.asrJuristic)
                put("arabicFont", settings.arabicFont.key)
                put("arabicFontSizeSp", settings.arabicFontSizeSp.toDouble())
                put("latinFontScale", settings.latinFontScale.toDouble())
                put("lineHeightMultiplier", settings.lineHeightMultiplier.toDouble())
                put("ayahSpacingDp", settings.ayahSpacingDp.toDouble())
                put("showTranslationFr", settings.showTranslationFr)
                put("showTranslationEn", settings.showTranslationEn)
                put("tajwidColorsEnabled", settings.tajwidColorsEnabled)
                put("wifiOnlyDownloads", settings.wifiOnlyDownloads)
                put("dailyGoalPages", settings.dailyGoalPages)
                put("selectedCityId", settings.selectedCityId)
                put("calculationMethodId", settings.calculationMethodId)
                put("highLatitudeRule", settings.highLatitudeRule)
                put("selectedMadhhabId", settings.selectedMadhhabId)
                put("istighfarTarget", settings.istighfarTarget)
                put("istighfarPhraseIndex", settings.istighfarPhraseIndex)
                put("muezzinId", settings.muezzinId)
                put("adhanModeFajr", settings.adhanModeFajr)
                put("adhanModeDhuhr", settings.adhanModeDhuhr)
                put("adhanModeAsr", settings.adhanModeAsr)
                put("adhanModeMaghrib", settings.adhanModeMaghrib)
                put("adhanModeIsha", settings.adhanModeIsha)
                put("showTransliterationInDhikr", settings.showTransliterationInDhikr)
                put("autoIstighfarReminder", settings.autoIstighfarReminder)
                put("istighfarHistoryJson", settings.istighfarHistoryJson)
                put("progressHistoryJson", settings.progressHistoryJson)
                put("readQuranStoryIds", settings.readQuranStoryIds.joinToString(","))
                put("ramadanStateJson", settings.ramadanStateJson)
                put("hajjUmrahStateJson", settings.hajjUmrahStateJson)
                put("autoSyncNearestMosque", settings.autoSyncNearestMosque)
                put("favoriteDhikrIds", settings.favoriteDhikrIds.joinToString(","))
                put("audioPlaylistsJson", settings.audioPlaylistsJson)
                put("aiProfileId", settings.aiProfileId)
                put("aiPersonality", settings.aiPersonality)
                put("aiTone", settings.aiTone)
                put("aiDepth", settings.aiDepth)
                put("hadithNotesJson", settings.hadithNotesJson)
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
            put("khatmaPages", JSONArray().apply {
                khatmaPages.forEach { put(JSONObject().put("p", it.page).put("c", it.cycleNumber).put("fr", it.firstReadAt).put("lr", it.lastReadAt)) }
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
