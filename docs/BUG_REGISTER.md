# Registre des bugs et résolutions — BISMILLAH

Dernière mise à jour : **2026-12-21**

| ID | Problème | Cause racine | Correction appliquée | Statut |
|---|---|---|---|---|
| `CI-01` | Échec Robolectric API 36 (`UnsupportedOperationException at DefaultSdkProvider.java:170`) | CI utilisait JDK 17 alors que Robolectric `4.16.1` + API 36 requiert Java 21 | Workflow `.github/workflows/build-apk.yml` migré vers **Temurin JDK 21** + garde-fous de toolchain (`docs/TOOLCHAIN_COMPATIBILITY.md`) | **Corrigé localement (synchro GitHub externe)** |
| `UI-01` | Flash blanc au lancement en mode sombre | Absence de `values-night/themes.xml` | Ajout de `app/src/main/res/values-night/themes.xml` (`windowBackground = #0B1412`) | **Corrigé** |
| `UI-02` | `ToggleRow` privé inaccessible dans `IslamicCalendarScreen.kt` | Fonction `private` définie dans un autre fichier | Helper local `CalendarToggleRow` + import `Switch` | **Corrigé** |
| `QOL-01` | Absence d'étude approfondie par appui long sur verset dans le lecteur | Seul le simple toucher ouvrait le menu d'actions basique | `combinedClickable` (appui long) + icône `Icons.Outlined.Info` (48.dp) + `AyahStudySheet` 6 onglets avec cache hors ligne Room V5 | **Corrigé** |
| `ENV-01` | Impossibilité de pousser vers GitHub / lancer Actions / créer une Release depuis ce conteneur | Absence de `.git` et de `gh` / identifiants GitHub | Bouton AI Studio **GitHub** exposé à l'utilisateur ; aucune fausse exécution distante déclarée | **Externe (attend action utilisateur)** |
| `ENV-02` | Absence de test instrumenté sur appareil physique Galaxy A05s | Aucun émulateur ni ADB dans ce conteneur | Tests Robolectric API 36 (30/30) + validation ZIP / `aapt2` / SHA-256 effectués | **Externe (à valider sur appareil)** |
