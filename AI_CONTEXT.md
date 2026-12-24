# AI_CONTEXT.md — BISMILLAH (بسم الله)

## Identité du projet
- **Nom officiel :** BISMILLAH — بسم الله (anciennement Rafiq Islam)
- **Application ID :** `com.aistudio.rafiqislam.kqmwzp` (NE PAS modifier)
- **Namespace :** `com.example` (NE PAS renommer)
- **SDK :** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`
- **Toolchain :** Temurin JDK `21`, Gradle Wrapper `9.3.1`, AGP `9.1.1`, Kotlin `2.4.21`, Jetpack Compose Material 3 (`2026.06.01`), Room `2.7.0` (**v5** avec `exportSchema = true` et migrations non destructives `MIGRATION_1_2` → `MIGRATION_4_5`), DataStore `1.1.7`, WorkManager `2.10.0`, Media3 `1.5.1`, OkHttp, Firebase AI Logic (optionnel).

## Règles critiques à préserver
1. **Textes coraniques protégés et séparés :** `quran_hafs.json.gz`, `quran_warsh.json.gz`, `quran_fr_hamidullah.json.gz` et `quran_en_sahih.json.gz` (114 sourates / 6 236 versets chacun) sont embarqués dans `app/src/main/assets/` et chargés par lots de 500 lignes via `QuranAssetLoader` (support `.json` décompressé AAPT2 et `.json.gz`). `scripts/ensure_quran_assets.py` vérifie leur intégrité (et les restaure depuis les sources officielles si la synchronisation texte GitHub omet les `.gz`). Ne jamais mélanger Hafs et Warsh ni altérer le texte arabe.
2. **Migrations Room non destructives :** `RafiqDatabase` est en **version 5** (`exportSchema = true`, schéma `app/schemas/com.example.data.local.RafiqDatabase/5.json`). Ne JAMAIS réintroduire `fallbackToDestructiveMigration`.
3. **Sécurité des clés API :** `ApiKeyStore` chiffre les clés via Android Keystore (`AES/GCM/NoPadding`) et détecte les clés illisibles (`isKeyUnreadable`). Jamais de clé en clair dans DataStore, les logs, Git ou les sauvegardes. `backup_rules.xml` et `data_extraction_rules.xml` excluent explicitement `rafiq_ai_keystore_vault.xml` et `backups/`.
4. **IA universelle & sécurité réseau :** `OpenAiCompatibleClient` impose HTTPS sur serveurs distants, bloque les redirections HTTP non-TLS (`followSslRedirects(false)` + intercepteur réseau), partage un pool `OkHttpClient` unique, supporte l'annulation coroutine via `suspendCancellableCoroutine` et ne bascule vers l'API de secours que sur erreurs temporaires (`408`/`429`/`5xx`/réseau/délai).
5. **Intégrité XML / ZIP / Téléchargements / Sauvegardes :**
   - `PodcastRssParser` et `BookImporter.parseXmlBook` rejettent toute déclaration `<!DOCTYPE`/`<!ENTITY` (anti-XXE) et vérifient manuellement chaque redirection HTTPS.
   - `BookImporter.parseEpubSafely` bloque Zip-Slip (`..`, `\`, chemins absolus/lecteurs).
   - `DownloadWorker` et `PodcastDownloadWorker` contrôlent l'espace libre (`StatFs`) et valident l'en-tête `Content-Range` sur HTTP 206.
   - `BackupManager` exige une empreinte SHA-256 64-hex valide avant toute écriture, exécute la restauration dans `db.withTransaction`, remappe les IDs de collections, déduplique les notes/signets et restaure préférences, historique et `khatma_pages`.
6. **Budget mémoire 4 Go RAM (Galaxy A05s) :** insertions Room par lots de 500, pagination SQL `LIMIT 25 OFFSET ...` pour les Hadiths, `PdfRenderer` page par page avec `bitmap.recycle()`.
7. **Permissions minimales :** `INTERNET` + `ACCESS_NETWORK_STATE` uniquement ; SAF (`OpenDocument` / `CreateDocument`) sans permissions de stockage larges ; `AlarmManager.setAndAllowWhileIdle` sans `SCHEDULE_EXACT_ALARM` ; boussole par capteurs sans localisation GPS.
8. **Signing Configs, Gradle & Robolectric :** préserver intégralement `signingConfigs` (`release` et `debugConfig`) et `testOptions.unitTests` (`https://repo.maven.apache.org/maven2`) dans `app/build.gradle.kts`, conserver le cache `~/.m2/repository/org/robolectric` + pré-fetch SHA-512 dans `.github/workflows/build-apk.yml`, et ne pas réintroduire `org.gradle.toolchains.foojay-resolver-convention` dans `settings.gradle.kts`.
9. **Enrichissement global (2026-12-23) :** toujours lire les villes et adhkar depuis `IslamicCatalogExtras.allCities` / `IslamicCatalogExtras.allAdhkar` (et non `IslamicCatalog` seul). Modèles domaine purs : `HomeDashboardModel` (préréglages + ordre de 11 cartes) et `ZakatCalculator` (multi-actifs Or/Argent + historique plafonné à 12 entrées). Recherche universelle sur **12** catégories (`UniversalLibrarySearch`). Préférences rétrocompatibles avec reset minuit (`DAILY_PRAYERS_DATE`, `DAILY_TASKS_DATE`). Vérification : **75/75** tests (`14` suites), **0** erreur Lint (`76` avertissements), APK debug `32 258 105` octets (`SHA-256: 23aa06086b87f0cc356a2c6f18ad678b04c2eb160b7e058fb6768e6b3992e5d7`).
