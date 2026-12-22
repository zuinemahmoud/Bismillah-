# Architecture Technique — BISMILLAH (بسم الله)

## Couches et persistance Room (`rafiq_islam.db`, **version 5**)
`RafiqDatabase` active désormais `exportSchema = true` (schéma généré dans `app/schemas/com.example.data.local.RafiqDatabase/5.json`) et préserve les données utilisateur sur toute la chaîne de migrations non destructives (`RoomMigrationTest`) :

- **v1 préservé** : `surahs`, `ayahs`, `bookmarks`, `notes`, `collections`, `collection_items`, `reading_history`, `memorization_progress`, `downloads`, `correction_reports`.
- **v2 (`MIGRATION_1_2`)** : `library_books`, `library_chapters`, `library_bookmarks`, `library_progress`, `khatma_pages`.
- **v3 (`MIGRATION_2_3`)** :
  - `riwaya_ayahs` (stockage séparé des transmissions coraniques : Hafs, Warsh, Qaloon, etc.).
  - `hadith_entries` + `hadith_collections_meta` (pagination SQL `LIMIT 25 OFFSET ...`).
  - `backup_snapshots` (suivi des emplacements indépendants `PRIMARY` et `SECONDARY`).
- **v4 (`MIGRATION_3_4`)** :
  - `podcast_feeds`, `podcast_episodes`, `podcast_bookmarks`.
  - `encyclopedia_favorites`, `encyclopedia_notes`, `encyclopedia_progress`.
- **v5 (`MIGRATION_4_5`)** :
  - `tafsir_cache` (cache hors ligne des Tafsirs consultés dans `AyahStudySheet`).
  - `recent_searches` (historique local de recherche universelle AR/FR/EN).

## Sécurité, intégrité & résilience réseau
- **Android Keystore (`ApiKeyStore`)** : chiffrement `AES/GCM/NoPadding` dans `rafiq_ai_keystore_vault.xml`. `hasApiKey()` vérifie le déchiffrement réel (`hasReadableApiKey()`) et `isKeyUnreadable()` signale les clés invalidées après restauration appareil.
- **Exclusion AutoBackup / Device Transfer** : `res/xml/backup_rules.xml` et `res/xml/data_extraction_rules.xml` excluent explicitement `rafiq_ai_keystore_vault.xml`, les préférences App Check et le répertoire `backups`.
- **Client IA (`OpenAiCompatibleClient`)** : pool `OkHttpClient` partagé, annulation coroutine native (`suspendCancellableCoroutine` → `call.cancel()`), plafond 4 Mo sur réponse IA, HTTPS obligatoire à distance, `followSslRedirects(false)` + intercepteur bloquant toute redirection HTTP non locale, failover strictement limité aux erreurs temporaires (`408`/`429`/`5xx`/réseau/délai).
- **Parseurs & Téléchargements sûrs** :
  - `PodcastRssParser` et `BookImporter.parseXmlBook` rejettent fail-closed `<!DOCTYPE` et `<!ENTITY` (anti-XXE) ; `BookImporter.parseEpubSafely` bloque `..`, `\`, chemins absolus et lecteurs (anti-Zip-Slip).
  - `DownloadWorker` (`suspend`, cap 45 Mo) et `PodcastDownloadWorker` contrôlent l'espace libre via `StatFs`, désactivent les redirections silencieuses non HTTPS et valident l'en-tête `Content-Range` sur reprise HTTP `206`.
- **Sauvegardes (`BackupManager`)** : empreinte **SHA-256 64-hex obligatoire** et schéma `1..3` validés avant toute modification ; aperçu préalable (`inspectInternalSlot` / `inspectUri`) + confirmation utilisateur ; transaction `db.withTransaction` ; remapping `oldCollectionId → newCollectionId`, déduplication et restauration des `khatma_pages`, de l'historique et des préférences non secrètes.
- **Prières & Fuseaux (`PrayerTimeCalculator`, `PrayerAlarmScheduler`)** : décalage horaire évalué au midi civil local (insensible aux transitions DST de nuit) ; calcul réel de `tomorrowTimes` ; IDs de notification déterministes ; rafraîchissement des widgets sur `BOOT_COMPLETED` / `DATE_CHANGED`.
- **Zero-permission storage** : `OpenDocument` / `CreateDocument` (SAF) sans permission de stockage large.

## Optimisation appareils modestes (4 Go RAM / Galaxy A05s)
- Assets Coran compressés en `.json.gz` (**~1,2 Mo** sur disque ; lecture `.json` ou `.json.gz` avec détection GZIP `0x1F 0x8B` dans `QuranAssetLoader`).
- Insertions Room par lots de **500 lignes**, pagination SQL des Hadiths (**25 entrées par page**) et rendu PDF page par page (`PdfRenderer` + `bitmap.recycle()`).
