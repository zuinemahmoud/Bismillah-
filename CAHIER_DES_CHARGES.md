# CAHIER_DES_CHARGES.md — BISMILLAH (بسم الله)

Dernière mise à jour vérifiée : **2026-12-22**

| Module | Statut | Preuve / Détails |
| :--- | :--- | :--- |
| Coran intégral Hafs & Warsh (114 / 6 236 chacun) hors ligne | **Opérationnel et testé** | `assets/quran_hafs.json.gz`, `quran_warsh.json.gz` + `QuranAssetLoader` + `RafiqV9Test` (`AssetManager` strict) + `scripts/ensure_quran_assets.py` |
| Traductions complètes FR (Hamidullah) & EN (Saheeh International) | **Opérationnel et testé** | `quran_fr_hamidullah.json.gz` & `quran_en_sahih.json.gz` (6 236 versets chacun) + `RafiqV9Test` |
| Appui long sur verset (`آية`) + `AyahStudySheet` 6 onglets | **Opérationnel et compilé** | Mode Versets & Mushaf, cache Room `tafsir_cache` (v5), `TafsirStudyClient`, `AsbabAlNuzulCatalog`, bouton IA |
| Autres Riwāyāt (Qaloon, Shu'bah, Ad-Duri, As-Susi, Al-Bazzi, Qunbul) | **Implémenté (réseau live non testé sur appareil)** | Téléchargement `RIWAYA_PACK` (`fawazahmed0/quran-api`) via `DownloadWorker` avec garde HTTPS & `StatFs` |
| Plein écran immersif & orientation lecteur | **Implémenté (UI à valider sur appareil)** | `WindowInsetsControllerCompat` + contrôle barre/mini-lecteur |
| Hadiths téléchargeables (10 collections) + 3 `SAMPLE_ONLY` | **Opérationnel (catalogue testé / réseau à valider sur appareil)** | `HadithCatalog` + `DownloadWorker` + pagination SQL 25/page |
| Al-Maktaba Al-Shamela MCP (`https://mcp.shamela.ws`) | **Opérationnel (parseur testé / live non testé sur appareil)** | `ShamelaMcpClient` (`shamela_find` / `shamela_open`), validation URL `https://` avant ouverture |
| Bibliothèque Universelle (SAF TXT/OpenITI/HTML/JSON/XML/EPUB/PDF) | **Opérationnel et testé** | `BookImporter` avec protection XXE (`parseXmlBook`), Zip-Slip (`parseEpubSafely`) et `BookImporter` testé |
| Podcasts & Histoires islamiques (RSS 2.0 + Archive.org + Media3) | **Opérationnel et testé** | `PodcastRssParser` (anti-XXE, redirections HTTPS vérifiées) + `PodcastDownloadWorker` (`StatFs`, HTTP 206 `Content-Range`) |
| Encyclopédie `موسوعة الإسلام` & Recherche Universelle | **Opérationnel et testé** | 25 Prophètes (`EncyclopediaScreen.kt` corrigé), Compagnons, Histoire, Maroc, Batailles, `recent_searches` |
| IA Universelle multi-connexions + Keystore + Failover | **Opérationnel et testé** | `OpenAiCompatibleClient` + `IslamicAiAssistant` + `ApiKeyStore` testés via `AiUniversalClientTest` (5/5) |
| Sauvegarde/Restauration dual (`PRIMARY`/`SECONDARY`, SAF, SHA-256) | **Opérationnel et testé** | Transaction atomique, remapping collections, `BackupAndSecurityTest` (5/5), exclusions backup XML |
| Horaires de prière DST-safe, Qibla, Calendrier Hégirien & Alarmes | **Opérationnel et testé** | MIDI civil pour fuseau DST, `tomorrowTimes` exact, `BootReceiver`, `PrayerAndWorkerTest` (3/3) |
| Base Room v5 non destructive & export de schéma | **Opérationnel et testé** | `exportSchema = true`, `5.json` généré, `RoomMigrationTest` (v1→v5 & v3→v5, 2/2) |
| CI GitHub Actions JDK 21, Robolectric & Corpus Coran | **Prêt localement / Synchro GitHub externe requise** | `.github/workflows/build-apk.yml` + `scripts/ensure_quran_assets.py` (**47/47** tests, **0** warning Kotlin, **0** erreur Lint) ; aucun `.git` ni `gh` dans ce conteneur cloud |
| Vérification sur appareil physique Samsung Galaxy A05s | **En attente (externe)** | Aucun émulateur / ADB disponible dans le conteneur |
