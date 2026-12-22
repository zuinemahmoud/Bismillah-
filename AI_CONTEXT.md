# AI_CONTEXT.md — Rafiq Islam V10

## Identité du projet
- **Nom :** Rafiq Islam — رفيق المسلم
- **Application ID :** `com.aistudio.rafiqislam.kqmwzp`
- **Namespace :** `com.example` (NE PAS renommer)
- **SDK :** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`
- **Toolchain :** Gradle Wrapper `9.3.1`, AGP `9.1.1`, Kotlin `2.4.21`, Jetpack Compose Material 3, Room `2.7.0` (**v3** avec `MIGRATION_1_2` et `MIGRATION_2_3` non destructives), DataStore `1.1.7`, WorkManager `2.10.0`, Media3 `1.5.1`, OkHttp, Firebase AI Logic (optionnel).

## Règles critiques à préserver
1. **Textes coraniques protégés et séparés :** `quran_hafs.json.gz` et `quran_warsh.json.gz` (114 sourates / 6 236 versets chacun) sont chargés par lots de 500 lignes via `QuranAssetLoader`. Ne jamais mélanger Hafs et Warsh ni altérer le texte arabe par l'IA.
2. **Migrations Room non destructives :** ne JAMAIS réintroduire `fallbackToDestructiveMigration`.
3. **Sécurité des clés API :** `ApiKeyStore` chiffre les clés via Android Keystore (`AES/GCM/NoPadding`). Jamais de clé en clair dans DataStore, les logs, Git ou les sauvegardes.
4. **IA double fournisseur :** `OpenAiCompatibleClient` impose HTTPS pour les serveurs distants (HTTP autorisé uniquement en réseau local LAN) et ne bascule vers le profil `FALLBACK` que sur erreurs temporaires (`408`, `429`, `5xx`, réseau, délai).
5. **Budget mémoire 4 Go RAM (Galaxy A05s) :** insertions Room par lots de 500, pagination SQL `LIMIT 25 OFFSET ...` pour les Hadiths, `PdfRenderer` page par page avec `bitmap.recycle()`.
6. **Permissions minimales :** SAF (`OpenDocument` / `CreateDocument`) uniquement pour l'import de livres et les sauvegardes.
7. **Signing Configs :** préserver intégralement `signingConfigs` (`release` et `debugConfig`) dans `app/build.gradle.kts`.
8. **`settings.gradle.kts` :** ne pas réintroduire `org.gradle.toolchains.foojay-resolver-convention:1.0.0`.

## Nouveaux modules V9/V10
- `assets/quran_hafs.json.gz`, `quran_warsh.json.gz`, `quran_fr_hamidullah.json.gz`, `quran_en_sahih.json.gz` (1,2 Mo total)
- `data/local/QuranAssetLoader.kt` (import hors ligne par lots préservant les Tafsirs déjà en cache)
- `data/catalog/RiwayaCatalog.kt` & `data/catalog/HadithCatalog.kt`
- `data/remote/ShamelaMcpClient.kt` (MCP `2025-03-26` réel vers `https://mcp.shamela.ws`)
- `ai/ApiKeyStore.kt`, `ai/OpenAiCompatibleClient.kt`, `ai/IslamicAiAssistant.kt` (orchestrateur dual + failover strict)
- `data/backup/BackupManager.kt` (2 sauvegardes indépendantes + SHA-256 + zéro fuite de clé)
- `ui/screens/ShamelaTabContent.kt`, `HadithBrowserTab.kt`, `SettingsAiAndBackupSection.kt`, `DownloadsScreen.kt` (refonte complète)
- `test/java/com/example/RafiqV9Test.kt` (tests Robolectric vérifiant 114/6 236 Hafs, Warsh, FR, EN, Shamela MCP, URL/failover IA, sauvegarde sans secrets)
