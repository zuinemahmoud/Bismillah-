# AI_CONTEXT.md — Rafiq Islam V7

## Identité du projet
- **Nom :** Rafiq Islam — رفيق المسلم
- **Package / Application ID :** `com.aistudio.rafiqislam.kqmwzp`
- **Namespace :** `com.example` (NE PAS renommer)
- **SDK :** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`
- **Toolchain :** Gradle Wrapper `9.3.1`, AGP `9.1.1`, Kotlin `2.4.21`, Jetpack Compose Material 3, Room `2.7.0` (v2 avec `MIGRATION_1_2` non destructive), DataStore `1.1.7`, WorkManager `2.10.0`, Media3 `1.5.1`, Firebase AI Logic (`Firebase.ai` + App Check).

## Règles critiques à préserver
1. **Texte coranique protégé :** `textUthmani` est toujours en arabe original, jamais altéré par l'IA ni remplacé par une traduction.
2. **Migrations Room non destructrices :** ne JAMAIS réintroduire `fallbackToDestructiveMigration`. Toute évolution de schéma doit fournir un objet `Migration(x, y)`.
3. **Budget mémoire (4 Go RAM / Galaxy A05s) :** ne jamais charger un livre entier en mémoire dans Compose. Utiliser `library_chapters` indexé, `ChapterHeader` léger pour la TOC, et `PdfRenderer` page par page avec `bitmap.recycle()`.
4. **Permissions minimales (Google Play compliant) :** utiliser exclusivement `ActivityResultContracts.OpenDocument()` pour l'import de livres locaux. Aucune permission `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES`.
5. **Respect des licences :** ne pas embarquer de contenu *Tahqiq* protégé issu d'Al-Shamela ou de PDF modernes non libres. Toujours afficher source, auteur, édition et licence.
6. **Signing Configs :** ne jamais supprimer ou modifier `signingConfigs` (`release` et `debugConfig`) dans `app/build.gradle.kts`.
7. **IA documentaire :** `IslamicAiAssistant` utilise **Firebase AI Logic** (pas de `GEMINI_API_KEY` codée en dur), précède toujours la génération d'une recherche locale multi-sources (Coran/Tafsir, Hadith, Articles, Bibliothèque) et renvoie des `AiSourceCitation` vérifiables.
8. **`settings.gradle.kts` :** ne pas réintroduire le plugin inutile `org.gradle.toolchains.foojay-resolver-convention:1.0.0` (cassait la CI en `UnknownPluginException`).

## Points d'entrée clés
- `MainActivity.kt` : navigation `ActiveScreen` (inclut `BookReader(bookId)`), RTL dynamique, `configureAppCheck` appelé en premier.
- `RafiqApplication.kt` : injection constructeur légère (`database`, `preferences`, `quranRepository`, `libraryRepository`, `bookImporter`, `audioController`, `aiAssistant`).
- `data/local/RafiqDatabase.kt` : Room v2 + `MIGRATION_1_2`.
- `data/catalog/LibraryCatalog.kt` : 14 catégories, 6 sources auditées, livres libres préchargés + fiches catalogue Shamela/OpenITI/Archive/Wikisource/Corpus.
- `data/library/BookImporter.kt` : import SAF sécurisé (`TXT`, `OPENITI_MD`, `HTML`, `JSON`, `XML` XXE-safe, `EPUB` Zip-Slip-safe, `PDF`).
- `service/DownloadWorker.kt` : reprise HTTP `Range` préservant `.part`, prévention doublons (`ExistingWorkPolicy.KEEP`), vérification SHA-256 finale.
- `domain/PrayerTimeCalculator.kt` : calcul solaire Habous Maroc + autres méthodes + `tomorrowFajrMillis` exact.
