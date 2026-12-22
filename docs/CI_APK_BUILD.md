# Documentation CI — Compilation APK Rafiq Islam

## Historique et cause exacte de l'échec (Run `#50944213224`)

- **Dépôt :** `zuinemahmoud/Bismillah-` (`main`)
- **Commit audité :** `245f57aeaa87917f6278bc46383524988189c0d9`
- **Workflow :** `.github/workflows/build-apk.yml`
- **Message exact dans GitHub Actions :**
  ```text
  gradlew wrapper script is missing from repository root.
  ```
- **Cause :** le dépôt contenait `settings.gradle.kts` (`:app`) et `gradle/wrapper/gradle-wrapper.properties` (configuré sur **Gradle 9.3.1**), mais les scripts et le binaire du Gradle Wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`) n'étaient pas présents dans l'arborescence GitHub. La compilation `:app:assembleDebug` n'a donc pas pu démarrer.

## Fichiers Gradle Wrapper restaurés

Les fichiers officiels du Wrapper ont été générés depuis l'installation locale Gradle `9.3.1` (`/opt/gradle/gradle-9.3.1/bin/gradle`) via :

```bash
gradle wrapper --gradle-version 9.3.1 --distribution-type bin
chmod +x gradlew
```

Fichiers présents et requis dans le dépôt :
- `gradlew` (exécutable, `chmod +x`)
- `gradlew.bat`
- `gradle/wrapper/gradle-wrapper.jar`
- `gradle/wrapper/gradle-wrapper.properties` (conservé sur `https://services.gradle.org/distributions/gradle-9.3.1-bin.zip`)

## Paramètres projet préservés

| Paramètre | Valeur |
| :--- | :--- |
| JDK CI | Temurin `17` |
| Gradle Wrapper | `9.3.1` (`bin`) |
| `compileSdk` / `targetSdk` | `37` |
| `minSdk` | `24` |
| `applicationId` | `com.aistudio.rafiqislam.kqmwzp` |
| `namespace` | `com.example` |
| Module | `:app` |
| Signature debug | `debugConfig` (`rootDir/debug.keystore`, généré silencieusement dans le runner si absent, alias `androiddebugkey`, RSA 2048) |

## Contrôles appliqués dans `.github/workflows/build-apk.yml`

1. Installation et vérification explicite du SDK Android **API 37** (`platform-tools`, `platforms;android-37.0` ou `platforms;android-37`, `build-tools;37.0.0`).
2. Vérification stricte de présence, non-vacuité et intégrité ZIP de :
   - `gradlew`
   - `gradlew.bat`
   - `gradle/wrapper/gradle-wrapper.jar`
   - `gradle/wrapper/gradle-wrapper.properties` (ciblant `gradle-9.3.1-`)
   Aucune régénération silencieuse du Wrapper n'est effectuée en CI.
3. Application de `chmod +x gradlew`, exécution de `./gradlew --version` et validation exacte de `Gradle 9.3.1`.
4. Génération temporaire et silencieuse de `debug.keystore` si absent (aucun matériel cryptographique affiché).
5. Compilation `./gradlew :app:assembleDebug --no-daemon --stacktrace`.
6. Validation de l'APK (`app/build/outputs/apk/debug/app-debug.apk`), structure ZIP, `package ID` exact via `aapt2`, taille et `SHA-256`.
7. Publication de l'artefact `rafiq-islam-debug-apk` (`retention-days: 30`, `if-no-files-found: error`).

## Historique des corrections CI

### 1. Run `#50944213224` (`245f57aeaa87917f6278bc46383524988189c0d9`) — Gradle Wrapper absent
- **Message exact :** `gradlew wrapper script is missing from repository root.`
- **Correction :** restauration de `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` via `gradle wrapper --gradle-version 9.3.1 --distribution-type bin` (`gradle-wrapper.properties` conservé sur Gradle `9.3.1`).

### 2. Commit `0d3dfa52d237041f7b94eb0943e1dfffa6ca96c2` — Plugin Foojay introuvable
- **Fichier / ligne :** `settings.gradle.kts`, ligne 15
- **Erreur exacte :** `org.gradle.api.plugins.UnknownPluginException` sur `org.gradle.toolchains.foojay-resolver-convention:1.0.0`.
- **Diagnostic :** recherche complète (`grep`) confirmant qu'aucun fichier du projet n'utilise `toolchain`, `jvmToolchain` ou `JavaLanguageVersion` ; le projet utilise uniquement `sourceCompatibility`/`targetCompatibility = JavaVersion.VERSION_11` dans `app/build.gradle.kts`, et la CI installe déjà explicitement Temurin JDK `17`.
- **Correction :** suppression uniquement de la ligne `plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }` dans `settings.gradle.kts`. `pluginManagement`, `dependencyResolutionManagement`, `rootProject.name`, `include(":app")`, les versions AGP/Kotlin/Compose/Firebase et les fonctionnalités sont intégralement préservés.

## Vérifications locales exécutées (après suppression de Foojay)

| # | Contrôle | Résultat |
| :--- | :--- | :--- |
| 1 | `./gradlew --version` | **`Gradle 9.3.1`** (révision `44f4e8d3122ee6e7cbf5a248d7e20b4ca666bda3`) |
| 2 | `./gradlew help --no-daemon --stacktrace` | **`BUILD SUCCESSFUL in 25s`** (`1 actionable task: 1 executed`) |
| 3 | `./gradlew :app:tasks --no-daemon` | Succès (tâches `:app` listées) |
| 4 | `./gradlew :app:assembleDebug --no-daemon --stacktrace` | **`BUILD SUCCESSFUL in 3m 55s`** (`39 actionable tasks: 39 executed`) |
| 5 | Présence et taille de `app/build/outputs/apk/debug/app-debug.apk` | Présent, non vide (`30M`, `31068122` octets) |
| 6 | Intégrité ZIP/APK (`python3 -m zipfile -t`) | Valide (`Done testing`) |
| 7 | Package ID (`aapt2 dump badging`) | **`com.aistudio.rafiqislam.kqmwzp`** (`versionCode=1`, `versionName=1.0`, `minSdk=24`, `targetSdk=37`, `compileSdk=37`) |
| 8 | SHA-256 | `f5fb3f604435f85755f4aa6fd49ad9ac65c040aeb078e4233b24050f118160c6` |
| 9 | Push Git / Run GitHub Actions / artefact `rafiq-islam-debug-apk` | **En attente de push sur `main` et d'exécution CI** |

- **Message de commit recommandé :** `fix(ci): remove unnecessary Foojay plugin resolution blocker`
- **Important :** ne pas déclarer la mission CI terminée avant le push sur `zuinemahmoud/Bismillah-`, la réussite de l'exécution GitHub Actions et la vérification de disponibilité de l'artefact `rafiq-islam-debug-apk`.
