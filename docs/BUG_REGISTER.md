# Registre des Bugs Corrigés — Rafiq Islam V7

| ID | Gravité | Composant | Cause exacte | Correction appliquée | Statut |
| :--- | :--- | :--- | :--- | :--- | :--- |
| BUG-001 | Critique | `PrayerTimeCalculator.kt` | Signe négatif erroné sur `asrAlt` plaçant Asr après Maghrib | Suppression du signe `-` dans le calcul d'altitude solaire Asr | Corrigé & testé |
| BUG-002 | Critique | `.github/workflows/build-apk.yml` | `android-actions/setup-android@v3` obsolète échouant sur `ubuntu-latest` | Remplacé par étape `sdkmanager` déterministe API 37 avec protection `SIGPIPE` | Corrigé |
| BUG-003 | Critique | Racine / `gradle/wrapper/` | `gradlew`, `gradlew.bat`, `gradle-wrapper.jar` absents sur GitHub (`#50944213224`) | Génération officielle Gradle `9.3.1` + vérification stricte CI | Corrigé |
| BUG-004 | Critique | `settings.gradle.kts` | Plugin inutile `org.gradle.toolchains.foojay-resolver-convention:1.0.0` (`UnknownPluginException`) | Suppression de la ligne 15 (aucun `jvmToolchain` utilisé) | Corrigé & compilé |
| BUG-005 | Critique | `RafiqDatabase.kt` | `.fallbackToDestructiveMigration(true)` risquant d'effacer toutes les données utilisateur lors d'une mise à jour | Supprimé ; remplacé par `MIGRATION_1_2` explicite et non destructive | Corrigé & compilé |
| BUG-006 | Majeur | `UserPreferences.kt` | Double comptage des pages relues (`if (page != prevPage)`) et absence de reset quotidien à minuit | Tracking par `read_date` + ensemble de pages distinctes + table `khatma_pages` | Corrigé & compilé |
| BUG-007 | Majeur | `PrayerTimeCalculator.kt` | `nextPrayer()` ajoutait `+ 86_400_000L` après Isha au lieu de calculer le vrai Fajr du lendemain | Calcul exact `tomorrowFajrMillis` avec date `J+1` | Corrigé & testé |
| BUG-008 | Majeur | `DownloadWorker.kt` | Suppression du fichier `.part` à l'arrêt (`isStopped`), pas de reprise HTTP `Range`, `ExistingWorkPolicy.REPLACE` | Préservation `.part`, entête `Range: bytes=N-`, SHA-256 final complet, `KEEP` anti-doublon | Corrigé & compilé |
| BUG-009 | Majeur | `PrayerAlarmScheduler.kt` | Un seul toggle global Adhan et aucun garde `POST_NOTIFICATIONS` avant `notify()` sur API 33+ | Toggles indépendants par prière (`adhanFajr`..`adhanIsha`) + vérification permission | Corrigé & compilé |
| BUG-010 | Mineur | `RafiqViewModel.kt` / `AssistantScreen.kt` | Assistant IA fondé uniquement sur les versets (pas sur Hadith/Articles/Bibliothèque) sans pastilles de source | Recherche multi-sources + `AiSourceCitation` affichées sous chaque réponse | Corrigé & compilé |
| BUG-011 | Majeur | `BookReaderScreen.kt` | Référence inexistante `arabicFontFamily` et fond `nightComfortWarmth` appliqué même en mode clair (perte de contraste) | Remplacé par `settings.arabicFont.toFontFamily()` et garde `readingVisuals.isDark` | Corrigé & compilé |
| WARN-001 | Mineur | `LibraryScreen`/`PrayerAndQiblaScreen`/`QuranHubScreen` | Avertissement dépréciation Compose `ScrollableTabRow` / `TabRow` | Non bloquant (suivi pour migration future vers `PrimaryScrollableTabRow` / `PrimaryTabRow`) | Ouvert |
