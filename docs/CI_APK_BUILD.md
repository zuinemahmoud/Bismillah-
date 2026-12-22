# Documentation CI & Build APK — BISMILLAH (بسم الله)

## Configuration CI vérifiée (`.github/workflows/build-apk.yml`)

| Paramètre | Valeur actuelle |
| :--- | :--- |
| **Dépôt officiel** | `https://github.com/zuinemahmoud/Bismillah-` (`main`) |
| **JDK CI** | **Temurin `21`** (`actions/setup-java@v4`, `java-version: '21'`) — obligatoire pour Robolectric `4.16.1` `@Config(sdk = [36])` |
| **Gradle Wrapper** | `9.3.1` (`bin`) — `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle-wrapper.properties` |
| **AGP / Kotlin** | AGP `9.1.1` / Kotlin `2.4.21` / Compose BOM `2026.06.01` |
| **SDK Android** | `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`, `build-tools;37.0.0` |
| **Identifiants Android** | `applicationId = com.aistudio.rafiqislam.kqmwzp` · `namespace = com.example` |
| **Signature debug CI** | Décodage de `debug.keystore.base64` si présent (préserve la compatibilité de mise à jour avec les APK debug précédents), sinon génération éphémère par `keytool` |
| **Cache & Pré-téléchargement Robolectric CI** | `actions/cache@v4` sur `~/.m2/repository/org/robolectric` + pré-téléchargement `curl --retry 6` depuis `https://repo.maven.apache.org/maven2` (repli `repo1`) + vérification `sha512sum` de `android-all-instrumented-16-robolectric-13921718-i7` (`.pom` & `.jar`) |
| **Vérification binaire** | `python3 -m zipfile -t`, vérification des corpus Coran dans `assets/`, `aapt2 dump badging`, `apksigner verify --print-certs` |
| **Publication Release** | Tag roulant `latest` mis à jour atomiquement via `gh release upload --clobber` + `gh release edit` (évite la suppression préalable destructrice) + tag horodaté `build-<shortsha>` |
| **Versioning optionnel Gradle** | `-PversionCode=...` et `-PversionName=...` supportés dans `app/build.gradle.kts` (défaut `1` / `"1.0"`) |

## Vérifications locales exécutées après correctif CI Robolectric & P2 (2026-12-22)

| Contrôle | Commande | Résultat vérifié |
| :--- | :--- | :--- |
| **Compilation Kotlin** | `./gradlew :app:compileDebugKotlin --console=plain --no-daemon` | **`BUILD SUCCESSFUL` — `0` erreur, `0` avertissement** |
| **Tests unitaires & Robolectric API 36** | `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain --no-daemon` | **`47 / 47` réussis** (`0` échec, `0` erreur, `0` ignoré) |
| **Test dépôt `.m2` vierge (simulation CI)** | Pré-fetch Apache Maven Central + `sha512sum` + `-Dmaven.repo.local=/tmp/test-ci-m2` | **`ExampleRobolectricTest` `BUILD SUCCESSFUL`** (vérification SHA-512 `.pom` & `.jar` OK) |
| **Android Lint** | `./gradlew :app:lintDebug --console=plain --no-daemon` | **`BUILD SUCCESSFUL` — `0` erreur** (`78` avertissements mineurs, `1` hint) |
| **Compilation APK debug** | `./gradlew :app:assembleDebug --console=plain --no-daemon` | **`BUILD SUCCESSFUL`** (`app/build/outputs/apk/debug/app-debug.apk`) |
| **Taille & ZIP APK** | `stat -c%s` & `python3 -m zipfile -t` | **`35 021 628` octets** (~33,4 MiB) · `Done testing` (valide) |
| **Assets Coran dans l'APK** | `python3 -m zipfile -l` | `assets/quran_hafs.json`, `quran_warsh.json`, `quran_fr_hamidullah.json`, `quran_en_sahih.json` présents |
| **Package ID & SDK (`aapt2`)** | `aapt2 dump badging` | `com.aistudio.rafiqislam.kqmwzp` · `versionCode='1'` · `minSdk='24'` · `targetSdk='37'` |
| **Signature (`apksigner`)** | `apksigner verify --print-certs` | Certificat V2 valide (`CN=Android Debug, O=Android, C=US`, SHA-256 `51f27a8f...`) |
| **SHA-256 APK debug** | `sha256sum` | `99996719b4c7ff72c8a2bf2654459356f37eabf07501456b14717c27ad835745` |

## Historique synthétique des correctifs CI

1. **Run `#50944213224` :** restauration de `gradlew`, `gradlew.bat` et `gradle-wrapper.jar` (`Gradle 9.3.1`).
2. **Commit `0d3dfa52d237` :** suppression de `org.gradle.toolchains.foojay-resolver-convention:1.0.0` dans `settings.gradle.kts`.
3. **Échec Robolectric API 36 :** passage de JDK 17 à **Temurin JDK 21** dans `.github/workflows/build-apk.yml`.
4. **Échec `FileNotFoundException` assets `.json.gz` :** détection automatique `.json` / `.json.gz` + en-tête GZIP dans `QuranAssetLoader` et `RafiqV9Test`.
5. **Audit forensique 2026-12-22 :** correction de `EncyclopediaScreen.kt:468` (`ProphetProfile.summary`), ajout du test `RoomMigrationTest` + `exportSchema = true` (`5.json`), vérification `apksigner` et mise à jour atomique de la release `latest`.
6. **Run `#50967734633` (`MavenArtifactFetcher.java:129` `ExecutionException -> IOException`) :**
   - Cause : `MavenRoboSettings` utilisait `https://repo1.maven.org/maven2` par défaut et `MavenArtifactFetcher` téléchargeait sans retry ni cache `~/.m2` sur runner CI vierge.
   - Correctif : configuration explicite de `https://repo.maven.apache.org/maven2` (`robolectric.dependency.repo.url` / `robolectric.dependency.repo.id`) dans `app/build.gradle.kts`, cache `~/.m2/repository/org/robolectric`, pré-fetch `curl --retry` + contrôle `sha512sum` dans `.github/workflows/build-apk.yml`, archivage des résultats JUnit en cas d'échec, dégradation propre Firebase (`AppCheckInit` & `IslamicAiAssistant`) et résolution des 3 avertissements Kotlin.

> **Limite environnementale :** ce conteneur n'a pas de `.git` ni de `gh` CLI. Pousser les changements vers `zuinemahmoud/Bismillah-` (`main`) via l'action **GitHub** d'AI Studio pour exécuter le workflow distant.
