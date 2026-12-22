# CAHIER_DES_CHARGES.md — Rafiq Islam V10

## Périmètre fonctionnel et statut vérifié

| Module | Statut | Preuve / Détails |
| :--- | :--- | :--- |
| Coran intégral Hafs (114 / 6 236) hors ligne | **Opérationnel et testé** | `assets/quran_hafs.json.gz` + `QuranAssetLoader` + `RafiqV9Test` |
| Coran intégral Warsh (114 / 6 236) hors ligne | **Opérationnel et testé** | `assets/quran_warsh.json.gz` + sélecteur dédié + `RafiqV9Test` |
| Traductions complètes FR & EN (6 236 chacune) | **Opérationnel et testé** | `quran_fr_hamidullah.json.gz` & `quran_en_sahih.json.gz` + `RafiqV9Test` |
| Autres Riwāyāt (Qaloon, Shu'bah, Ad-Duri, As-Susi, Al-Bazzi, Qunbul) | **Implémenté (non testé sur appareil)** | Téléchargement `RIWAYA_PACK` via `DownloadWorker` ; autres lectures absentes du CDN honnêtement documentées |
| Lecture plein écran immersif Android 15 + orientation | **Implémenté (non testé sur appareil)** | `WindowInsetsControllerCompat` + suppression `NavigationBar`/`MiniAudioPlayerBar`/`safeDrawing` |
| Hadiths complets téléchargeables (10 collections) | **Implémenté (non testé sur appareil)** | `HadithCatalog` + `DownloadWorker` + `HadithBrowserContent` SQL 25/page |
| Hadiths `SAMPLE_ONLY` (Riyad, Bulugh, Adab) | **Partiel / Bloqué par source externe** | Étiquetés honnêtement (absents en intégralité du CDN ouvert) |
| Al-Maktaba Al-Shamela MCP réel (`https://mcp.shamela.ws`) | **Opérationnel (parseur testé) / live non testé sur appareil** | `ShamelaMcpClient` (`shamela_find` / `shamela_open`), lecture RTL intégrée et sauvegarde locale |
| Centre de téléchargements avancé (`StatFs`, lot, pause/reprise/SHA-256) | **Implémenté (non testé sur appareil)** | `DownloadsScreen.kt` + `DownloadWorker.kt` |
| Double API IA indépendante + Android Keystore | **Opérationnel (logique testée) / UI non testée sur appareil** | `ApiKeyStore` AES-256/GCM + `OpenAiCompatibleClient` + `SettingsAiAndBackupSection` |
| Deux sauvegardes indépendantes (interne + SAF + SHA-256) | **Opérationnel (sérialisation testée) / SAF non testé sur appareil** | `BackupManager.kt` (`PRIMARY`/`SECONDARY`, zéro clé API exportée) |
| Room v3 non destructif | **Implémenté & compilé** | `MIGRATION_1_2` + `MIGRATION_2_3` sans `fallbackToDestructiveMigration` |
| Langues AR (RTL) / FR / EN, thèmes Clair/Sombre/OLED, Prières Habous, Qibla, Audio Media3 | **Opérationnel et compilé (tests unitaires OK)** | Préservés intégralement depuis V7 |
| CI GitHub Actions / Release APK distante | **Bloqué en conteneur cloud** | Aucun `.git` ni identifiant GitHub ; à pousser via le bouton **GitHub** d'AI Studio |
| Tests instrumentés Galaxy A05s (4 Go RAM / Android 15) | **Non exécutable en conteneur cloud** | Aucun émulateur / ADB disponible |
