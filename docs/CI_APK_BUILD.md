# Documentation CI & Build Release — BISMILLAH (بسم الله)

## Configuration CI vérifiée (`.github/workflows/build-apk.yml`)

| Paramètre | Valeur actuelle |
| :--- | :--- |
| **Dépôt officiel** | `https://github.com/zuinemahmoud/Bismillah-` (`main` / `master`) |
| **JDK CI** | **Temurin `21`** (`actions/setup-java@v4`, `java-version: '21'`) — obligatoire pour Robolectric `4.16.1` |
| **Gradle Wrapper** | `9.3.1` (`bin`) — `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle-wrapper.properties` |
| **AGP / Kotlin** | AGP `9.1.1` / Kotlin `2.4.21` / Compose BOM `2026.06.01` |
| **SDK Android** | `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`, `build-tools;37.0.0` |
| **Identifiants Android** | `applicationId = com.aistudio.rafiqislam.kqmwzp` · `namespace = com.example` |
| **Sorties Release** | **`app-release.apk`** (R8 + resources shrinked + signé) et **`app-release.aab`** (Google Play Bundle) + `.sha256` + `mapping.txt` |
| **Signature Release CI** | Utilise les secrets GitHub (`RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_PASSWORD`, alias `upload`) ; génère un keystore CI éphémère (`upload`) si les secrets ne sont pas encore configurés |
| **Cache & Pré-téléchargement Robolectric CI** | `actions/cache@v4` sur `~/.m2/repository/org/robolectric` + pré-téléchargement `curl --retry 6` + vérification `sha512sum` pour les SDK API **34, 35 et 36** (`14-robolectric-10818077-i7`, `15-robolectric-13954326-i7`, `16-robolectric-13921718-i7`) |
| **Vérification binaire** | `unzip -t`, vérification des 4 corpus Coran dans `assets/` (APK) et `base/assets/` (AAB), `aapt2 dump badging`, `apksigner verify --print-certs`, `jarsigner -verify` |
| **Publication Release** | Tag roulant `latest` mis à jour atomiquement (`gh release upload --clobber` + `gh release edit`) + archive horodatée `build-<shortsha>` avec `app-release.apk`, `app-release.aab` et leurs `.sha256` |
| **Versioning Gradle** | `-PversionCode` (défaut CI: `github.run_number`) et `-PversionName` (défaut CI: `1.0.<run_number>`) supportés dans `app/build.gradle.kts` |

## Configuration des Secrets GitHub pour une signature Release permanente

Sans ces secrets, le workflow génère un keystore CI éphémère et produit tout de même `app-release.apk` et `app-release.aab`. Pour conserver **la même clé de signature** entre toutes les mises à jour (ou pour publier sur Google Play) :

1. Créer un keystore avec l'alias **`upload`** (obligatoire dans `app/build.gradle.kts`) :
   ```bash
   keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Encoder le fichier en Base64 sans retours à la ligne :
   ```bash
   base64 -w 0 my-upload-key.jks
   ```
3. Ajouter ces **3 Secrets** dans GitHub → *Settings → Secrets and variables → Actions* :
   - `RELEASE_KEYSTORE_BASE64` : contenu Base64 de `my-upload-key.jks`
   - `RELEASE_STORE_PASSWORD` : mot de passe du keystore
   - `RELEASE_KEY_PASSWORD` : mot de passe de la clé `upload`

## Historique synthétique des correctifs CI

1. **Run `#50944213224` :** restauration de `gradlew`, `gradlew.bat` et `gradle-wrapper.jar` (`Gradle 9.3.1`).
2. **Commit `0d3dfa52d237` :** suppression de `org.gradle.toolchains.foojay-resolver-convention:1.0.0` dans `settings.gradle.kts`.
3. **Échec Robolectric API 36 :** passage de JDK 17 à **Temurin JDK 21** dans `.github/workflows/build-apk.yml`.
4. **Échec `MavenArtifactFetcher.java:129` :** cache `~/.m2/repository/org/robolectric`, pré-téléchargement avec `curl --retry 6` + vérification `sha512sum`.
5. **Correctif complet Release & Robolectric multi-SDK :**
   - Pré-téléchargement des 3 SDK Robolectric réellement utilisés (`API 34`, `API 35`, `API 36`) et ajout explicite de `@Config(sdk = [36])` sur `Lot11`..`Lot14`.
   - Rafraîchissement automatique de `commandlinetools` si le `sdkmanager` préinstallé du runner ne liste pas `platforms;android-37`.
   - Limitation mémoire CI (`-Dorg.gradle.workers.max=2`) pour la stabilité R8 + LintVital sur `ubuntu-latest`.
   - Passage du workflow de `assembleDebug` à une vraie build **Release** signée (`:app:assembleRelease` + `:app:bundleRelease`) publiant `app-release.apk` et `app-release.aab` dans GitHub Releases.

> **Limite environnementale :** ce conteneur n'a pas de `.git` ni de `gh` CLI. Pousser les changements vers `zuinemahmoud/Bismillah-` (`main`) via l'action **GitHub** d'AI Studio pour exécuter le workflow distant.
