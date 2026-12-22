# Rapport d'Audit Forensique Complet — BISMILLAH (بسم الله)

Date de l'audit : **2026-12-22**  
Application : **BISMILLAH — بسم الله** (`applicationId = com.aistudio.rafiqislam.kqmwzp`, `namespace = com.example`, `minSdk = 24`, `targetSdk/compileSdk = 37`)

## 1. Résumé exécutif

Une inspection approfondie de l'ensemble du projet (fichiers Kotlin, Room DAO/Entités/Migrations, Workers, BroadcastReceivers, parseurs XML/ZIP, client IA, sauvegarde/restauration, manifeste Android, règles de sauvegarde, dépendances, tests et workflow CI) a permis d'identifier **11 défauts et risques techniques réels** (dont **1 erreur de compilation cachée** dans `EncyclopediaScreen.kt`, **3 failles de sécurité/confidentialité**, **3 bugs de fiabilité réseau/données** et **2 défauts de planification DST/sauvegarde**), tous corrigés et couverts par de nouveaux tests automatisés.

## 2. Anomalies identifiées et corrections apportées

| Domaine | Anomalie auditée | Risque / Impact | Correction appliquée | Fichier(s) |
|---|---|---|---|---|
| **Compilation UI** | Référence inexistante `p.summary.fr` sur `ProphetProfile` | Échec de `:app:compileDebugKotlin` sur le bouton « Approfondir avec l'IA » | Remplacé par `p.mission.fr` et `p.lessons.fr` | `ui/screens/EncyclopediaScreen.kt` |
| **AutoBackup & Clés** | `backup_rules.xml` vide et `data_extraction_rules.xml` incomplet (`TODO`) | Export cloud/transfert potentiel de `rafiq_ai_keystore_vault.xml` | Exclusion explicite de `rafiq_ai_keystore_vault.xml`, préférences App Check et dossier `backups` | `res/xml/backup_rules.xml`, `data_extraction_rules.xml` |
| **Android Keystore** | `ApiKeyStore.hasApiKey()` vérifiait seulement la non-vacuité du texte chiffré | Faux positif UI quand la clé Keystore est invalidée/corrompue | Ajout de `hasReadableApiKey()` et `isKeyUnreadable()` avec alerte UI dédiée | `ai/ApiKeyStore.kt`, `SettingsAiAndBackupSection.kt` |
| **XXE & Redirections RSS/XML** | Features DTD parfois ignorées selon parseur Android + redirections HTTP automatiques | Injection d'entités externes XML ou rétrogradation `https → http` | Rejet fail-closed `<!DOCTYPE`/`<!ENTITY` avant parsing + boucle de redirection manuelle max 5 sauts vérifiant HTTPS | `PodcastRssParser.kt`, `BookImporter.kt` |
| **Zip-Slip EPUB** | Vérification Zip-Slip insuffisante face aux séparateurs `\` et segments | Échappement potentiel sur noms d'entrée malformés | Normalisation `\` → `/`, rejet `/`, `:` et tout segment `..`, plus repli `uri.lastPathSegment` | `BookImporter.kt` |
| **Téléchargements & RAM** | Redirections SSL non contrôlées, `runBlocking` dans `DownloadWorker`, append HTTP 206 sans vérifier `Content-Range`, absence de garde `StatFs` sur podcasts | Corruption de fichiers `.part`, saturation disque, risque OOM | `followSslRedirects(false)` + intercepteur HTTPS, `StatFs` (16/24 Mo marge), vérification `Content-Range: bytes <offset>-`, `downloadToString` `suspend` plafonné à 45 Mo | `DownloadWorker.kt`, `PodcastDownloadWorker.kt` |
| **Client IA OkHttp** | Création d'un nouveau `OkHttpClient()` à chaque appel, absence d'annulation coroutine, risque de fuite sur redirection HTTP | Fuite de threads/sockets, appels bloqués après fermeture écran | `baseClient` partagé, `suspendCancellableCoroutine` annulant le `Call` OkHttp, plafond 4 Mo, rejet redirection HTTP distante | `ai/OpenAiCompatibleClient.kt`, `SettingsAiAndBackupSection.kt` |
| **Sauvegarde / Restauration** | Perte des `collection_items` après réattribution d'ID Room, doublons notes/signets, oubli `khatma_pages`/historique/préférences, pas d'aperçu préalable | Corruption logique silencieuse lors d'une restauration | SHA-256 64-hex obligatoire, `db.withTransaction`, remapping `oldId → newId`, déduplication, restauration complète + dialogue de confirmation préalable | `BackupManager.kt`, `Daos.kt`, `UserPreferences.kt`, `RafiqApplication.kt`, `RafiqViewModel.kt`, `SettingsAiAndBackupSection.kt` |
| **Prières DST & Alarmes** | Décalage horaire évalué à l'heure courante + `tomorrowTimes = timeMs + 86_400_000L` | Décalage d'1 h les jours de changement d'heure avant 02:00/03:00 | Décalage évalué au **midi civil local (`12:00:00`)** + calcul astronomique réel du lendemain + notification IDs déterministes + MAJ widget au boot | `PrayerTimeCalculator.kt`, `PrayerAlarmScheduler.kt`, `PrayerAndWorkerTest.kt` |
| **Schéma Room & Migrations** | `exportSchema = false` sur Room v5 et absence de test de migration historique | Impossibilité d'auditer l'évolution v1→v5 | `exportSchema = true`, `5.json` généré, `androidx.room:room-testing:2.7.0`, `RoomMigrationTest` (v1→v5 et v3→v5) | `RafiqDatabase.kt`, `app/build.gradle.kts`, `libs.versions.toml`, `RoomMigrationTest.kt` |
| **CI & Traçabilité** | Keystore CI éphémère au lieu de `debug.keystore.base64`, suppression release avant re-upload, absence de `apksigner` | Perte de continuité de mise à jour debug | Décodage `debug.keystore.base64`, `apksigner verify --print-certs`, release `latest` via `gh release upload --clobber` | `.github/workflows/build-apk.yml`, `SourceLicenseRegistry.kt`, `QuranAssetLoader.kt`, `LibraryScreen.kt`, `BookReaderScreen.kt`, `ShamelaTabContent.kt` |

## 3. Résultats des vérifications après correctif CI Robolectric & P2 (2026-12-22)

- **Compilation Kotlin (`./gradlew :app:compileDebugKotlin`) :** **0 erreur, 0 avertissement** (correction de `EncyclopediaScreen.kt` `AutoMirrored.Filled.MenuBook`, `IslamicCalendarScreen.kt` `Locale.forLanguageTag`, `PodcastsScreen.kt` safe-call inutile).
- **Tests unitaires & Robolectric (`./gradlew :app:testDebugUnitTest --rerun-tasks`) :** **47 / 47 réussis** (`0` échec, `0` erreur, `0` ignoré) :
  - `AiUniversalClientTest` (**5/5**), `BackupAndSecurityTest` (**5/5**), `BismillahMissionTest` (**11/11**), `ExampleRobolectricTest` (**1/1**), `ExampleUnitTest` (**1/1**), `PrayerAndWorkerTest` (**3/3**), `RafiqIntegrityTest` (**7/7**), `RafiqV7Test` (**4/4**), `RafiqV9Test` (**8/8**), `RoomMigrationTest` (**2/2**).
- **Preuve P0 Robolectric hors cache préalable :** pré-téléchargement Apache Maven Central (`https://repo.maven.apache.org/maven2`) + contrôle `sha512sum` dans un dépôt `.m2` vierge + exécution `ExampleRobolectricTest` réussie.
- **Android Lint (`./gradlew :app:lintDebug`) :** **0 erreur** (`78` avertissements mineurs, `1` hint).
- **APK debug (`./gradlew :app:assembleDebug`) :**
  - Chemin : `app/build/outputs/apk/debug/app-debug.apk`
  - Taille : **35 021 628 octets** (~33,4 MiB)
  - SHA-256 : `99996719b4c7ff72c8a2bf2654459356f37eabf07501456b14717c27ad835745`
  - `python3 -m zipfile -t` : **OK** · Assets Coran présents (`hafs`, `warsh`, `fr`, `en`)
  - `aapt2 dump badging` : `com.aistudio.rafiqislam.kqmwzp`, `minSdk=24`, `targetSdk=37`
  - `apksigner verify --print-certs` : Certificat Debug V2 valide (`51f27a8f...`)

## 4. Points nécessitant une action externe (hors conteneur)

1. **Synchronisation GitHub & CI distante :** aucun `.git` ni `gh` CLI n'est présent dans ce conteneur ; utiliser l'action **GitHub** d'AI Studio pour pousser sur `zuinemahmoud/Bismillah-` (`main`) et lancer le workflow `build-apk.yml`.
2. **Test sur appareil réel :** installer l'APK produit sur un appareil Android physique (ex. Samsung Galaxy A05s Android 15 / 4 Go RAM) pour valider l'affichage, le lecteur Media3, PdfRenderer et la restauration SAF en conditions réelles.
