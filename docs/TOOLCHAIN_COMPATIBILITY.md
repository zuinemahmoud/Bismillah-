# Compatibilité Toolchain — BISMILLAH (بسم الله)

Ce document fige la matrice de compatibilité vérifiée de la chaîne de compilation Android afin d'éviter toute régression CI lors des futures mises à jour.

## Matrice vérifiée (2026-12-22)

| Composant | Version vérifiée | Notes de compatibilité |
| :--- | :--- | :--- |
| **JDK (CI & local)** | **Temurin 21** | **OBLIGATOIRE** pour Robolectric `4.16.1` avec `@Config(sdk = [36])`. JDK 17 échoue avec `UnsupportedOperationException at DefaultSdkProvider.java:170`. |
| **Gradle Wrapper** | `9.3.1` (`bin`) | `gradlew`, `gradlew.bat`, `gradle-wrapper.jar` et `gradle-wrapper.properties` doivent tous être versionnés et intacts. |
| **AGP** | `9.1.1` | Support Kotlin intégré ; ne pas modifier la version des plugins Kotlin Gradle sans validation complète. |
| **Kotlin / Compose plugin** | `2.4.21` | Aligné avec AGP `9.1.1` et Compose BOM `2026.06.01`. |
| **compileSdk / targetSdk** | `37` | `build-tools;37.0.0` et `platforms;android-37.0` (ou `platforms;android-37`). |
| **minSdk** | `24` | Android 7.0+. |
| **Bytecode cible JVM** | `11` (`JavaVersion.VERSION_11`) | Maintenu pour compatibilité Android/DESUGAR. |
| **Robolectric** | `4.16.1` | Nécessite JDK 21 pour exécuter l'environnement Android API 36. |
| **Room** | `2.7.0` | **Version 5** (`exportSchema = true`, schéma `app/schemas/com.example.data.local.RafiqDatabase/5.json`), migrations non destructives `1→2`, `2→3`, `3→4`, `4→5` + `androidx.room:room-testing:2.7.0`. Jamais de `fallbackToDestructiveMigration`. |
| **Media3 (ExoPlayer/Session)** | `1.5.1` | Service unique `QuranAudioService` partagé entre Coran, Radio et Podcasts/Histoires. |
| **WorkManager** | `2.10.0` | Téléchargements Coran/Hadith et Podcasts hors ligne (Wi-Fi optionnel, `StatFs`, reprise `Content-Range` HTTP 206). |
| **applicationId** | `com.aistudio.rafiqislam.kqmwzp` | **Conservé** pour compatibilité de mise à jour avec les installations existantes. |
| **namespace** | `com.example` | Conservé pour compatibilité des ressources `R` et du package Kotlin. |

## Cause historique de l'échec JDK 17 / Robolectric API 36

- **Erreur :** `java.lang.UnsupportedOperationException at DefaultSdkProvider.java:170`
- **Tests concernés :** tests Robolectric configurés avec `@Config(sdk = [36])`.
- **Cause racine :** Robolectric `4.16.1` exige un runtime **Java 21** pour charger le SDK instrumenté Android API 36.
- **Correction permanente :**
  1. `.github/workflows/build-apk.yml` passe sur `actions/setup-java@v4` avec `java-version: '21'`.
  2. Une garde précoce `Early Toolchain & Compatibility Guard` échoue immédiatement avec un message explicite si le JDK n'est pas en version 21 ou si un fichier du Gradle Wrapper manque / diverge de `9.3.1`.

## Cause de l'échec `MavenArtifactFetcher.java:129` (`ExecutionException -> IOException`)

- **Erreur CI (`Run #50967734633`) :** les 7 classes `@RunWith(RobolectricTestRunner::class)` `@Config(sdk = [36])` échouaient à `MavenArtifactFetcher.java:129`.
- **Cause racine :** Robolectric `4.16.1` pointe par défaut vers `https://repo1.maven.org/maven2` (`MavenRoboSettings`) et télécharge `org.robolectric:android-all-instrumented:16-robolectric-13921718-i7` (~204 Mo) via `java.net.URL` sans retry ; de plus, `setup-gradle@v4` ne met pas `~/.m2/repository` en cache.
- **Correction permanente :**
  1. `app/build.gradle.kts` (`testOptions.unitTests.all`) force `robolectric.dependency.repo.id=mavenCentral` et `robolectric.dependency.repo.url=https://repo.maven.apache.org/maven2` (compatible Configuration Cache).
  2. `.github/workflows/build-apk.yml` met en cache `~/.m2/repository/org/robolectric`, pré-télécharge avec `curl --retry 6` et vérifie le digest **SHA-512** des fichiers `.pom` et `.jar` avant `./gradlew :app:testDebugUnitTest`.

## Règles de mise à jour

1. Ne jamais modifier isolément Gradle, AGP, Kotlin, Room ou Robolectric.
2. Avant toute mise à jour, vérifier la matrice officielle AGP / Gradle / JDK / Robolectric.
3. Ne jamais supprimer ou abaisser `@Config(sdk = [36])` pour contourner une erreur de JDK ou de réseau.
4. Ne jamais ajouter de plugin `foojay-resolver-convention` (inutile tant que la CI installe explicitement Temurin JDK 21).
5. Ne jamais supprimer ou modifier `signingConfigs` (`release` / `debugConfig`).
