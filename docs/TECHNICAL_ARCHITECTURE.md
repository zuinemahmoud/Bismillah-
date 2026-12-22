# Architecture Technique — Rafiq Islam V7

## Couches et séparation des données
- **UI (Jetpack Compose Material 3)** : `MainActivity.kt` (`ActiveScreen`), écrans modulaires dans `ui/screens/` (incluant `LibraryScreen.kt` et `BookReaderScreen.kt`).
- **État (`RafiqViewModel`)** : `StateFlow` avec `collectAsStateWithLifecycle`, injection constructeur depuis `RafiqApplication`.
- **Persistance Room (`rafiq_islam.db`, v2)** :
  - **v1 préservé** : `surahs`, `ayahs`, `bookmarks`, `notes`, `collections`, `collection_items`, `reading_history`, `memorization_progress`, `downloads`, `correction_reports`.
  - **v2 ajouté via `MIGRATION_1_2` non destructive** (aucun `fallbackToDestructiveMigration`) :
    - `library_books` (métadonnées, source, licence, format, SHA-256, indexé sur `category`, `sourceId`, `language`).
    - `library_chapters` (texte segmenté par chapitre/page, indexé sur `bookId`, chargé à la demande).
    - `library_bookmarks` (signets indépendants des métadonnées).
    - `library_progress` (dernier chapitre/page, offset, durée de lecture).
    - `khatma_pages` (pages Mushaf distinctes par cycle de Khatma).
- **Préférences (`UserPreferencesRepository` / DataStore)** : thème, langue, police/taille arabe, offsets de prière, switches Adhan par prière (`adhanFajr`..`adhanIsha`), `read_date` et `read_pages_today_set` (reset automatique à minuit).
- **Services Android** :
  - `QuranAudioService` + `AudioPlayerController` (Media3 `ExoPlayer` + `MediaSessionService`).
  - `DownloadWorker` (WorkManager, reprise HTTP `Range`, préservation `.part`, anti-doublon `ExistingWorkPolicy.KEEP`, SHA-256 sur fichier assemblé).
  - `PrayerAlarmScheduler` (`setAndAllowWhileIdle`, canaux Adhan + Fajr, garde `POST_NOTIFICATIONS` API 33+, `BootReceiver`).
- **IA documentaire** : `IslamicAiAssistant` (Firebase AI Logic + App Check) alimenté par recherche locale multi-sources (`Coran/Tafsir`, `Hadith`, `Articles`, `library_chapters`).

## Sécurité et optimisation 4 Go RAM (ex. Samsung Galaxy A05s)
- **Zéro permission de stockage large** : import de livres via `ActivityResultContracts.OpenDocument()` (SAF).
- **Sécurité des parsers (`BookImporter`)** : protection **Zip Slip** sur EPUB (plafond 25 Mo décompressés), protection **XXE** sur XML (`process-docdecl = false`), assainissement HTML sans WebView, plafond 80 Mo par fichier importé.
- **Rendu PDF basse mémoire** : `android.graphics.pdf.PdfRenderer` page par page, largeur bornée à `1080px` et `bitmap.recycle()` systématique.
- **Pas de chargement intégral en mémoire** : TOC construite via la projection légère `ChapterHeader`, recherche plein texte via SQL `LIKE ... LIMIT 40`.
