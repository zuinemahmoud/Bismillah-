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

## Vérifications locales exécutées

| # | Contrôle | Résultat |
| :--- | :--- | :--- |
| 1 | Fichiers Wrapper (`gradlew`, `gradlew.bat`, `gradle-wrapper.jar`, `gradle-wrapper.properties`) | Présents et non vides (`gradle-wrapper.jar` ZIP valide, `46175` octets) |
| 2 | Permissions `gradlew` | Exécutable (`-rwxr-xr-x`, `8618` octets) |
| 3 | `./gradlew --version` | **`Gradle 9.3.1`** (révision `44f4e8d3122ee6e7cbf5a248d7e20b4ca666bda3`) |
| 4 | `./gradlew :app:tasks --no-daemon` | Succès (tâches `:app` listées) |
| 5 | `./gradlew :app:assembleDebug --no-daemon --stacktrace` | **`BUILD SUCCESSFUL in 22s`** (`39 actionable tasks: 39 up-to-date`) |
| 6 | Présence et taille de `app/build/outputs/apk/debug/app-debug.apk` | Présent, non vide (`30M`, `31081398` octets) |
| 7 | Intégrité ZIP/APK (`python3 -m zipfile -t`) | Valide (`Done testing`) |
| 8 | Package ID (`aapt2 dump badging`) | **`com.aistudio.rafiqislam.kqmwzp`** (`versionCode=1`, `versionName=1.0`, `minSdk=24`, `targetSdk=37`, `compileSdk=37`) |
| 9 | SHA-256 | `a71b7f3cc24b7df8fca2fd332442a09f485c45cf93c8ae424e3f52e3c7ef95d8` |
| 10 | Artefact GitHub `rafiq-islam-debug-apk` | **En attente de push et d'exécution GitHub Actions** |

- **Message de commit recommandé :** `fix(ci): restore complete Gradle wrapper and unblock APK build`
- **Important :** avant de considérer le pipeline comme résolu, vérifier après le push sur GitHub que `gradlew`, `gradlew.bat` et `gradle/wrapper/gradle-wrapper.jar` sont bien versionnés dans `zuinemahmoud/Bismillah-`, que l'exécution GitHub Actions est verte et que l'artefact `rafiq-islam-debug-apk` est téléchargeable.
- **Note export AI Studio :** si la synchronisation GitHub ignore `gradle-wrapper.jar` ou `gradlew`, les ajouter manuellement dans le dépôt local via `gradle wrapper --gradle-version 9.3.1 --distribution-type bin` puis pousser sur `main`.
