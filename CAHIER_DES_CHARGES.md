# CAHIER_DES_CHARGES.md — BISMILLAH (بسم الله)

Dernière mise à jour vérifiée : **2026-12-23**

| Module | Statut | Preuve / Détails |
| :--- | :--- | :--- |
| Coran intégral Hafs & Warsh (114 / 6 236 chacun) hors ligne | **Opérationnel et testé** | `assets/quran_hafs.json.gz`, `quran_warsh.json.gz` + `QuranAssetLoader` + `RafiqV9Test` + `11` polices TTF |
| Traductions complètes FR (Hamidullah) & EN (Saheeh International) | **Opérationnel et testé** | `quran_fr_hamidullah.json.gz` & `quran_en_sahih.json.gz` (6 236 versets chacun) + `RafiqV9Test` |
| Appui long sur verset (`آية`) + `AyahStudySheet` 6 onglets + **comparaison 2 Tafsirs** | **Opérationnel et compilé** | Mode Versets & Mushaf, `tafsir_compare_toggle`, cache Room `tafsir_cache` (v5), `TafsirStudyClient`, `AsbabAlNuzulCatalog`, bouton IA |
| Autres Riwāyāt (Qaloon, Shu'bah, Ad-Duri, As-Susi, Al-Bazzi, Qunbul) | **Implémenté (réseau live non testé sur appareil)** | Téléchargement `RIWAYA_PACK` (`fawazahmed0/quran-api`) via `DownloadWorker` avec garde HTTPS & `StatFs` |
| Plein écran immersif & orientation lecteur | **Implémenté (UI à valider sur appareil)** | `WindowInsetsControllerCompat` + contrôle barre/mini-lecteur |
| Accueil « Ma journée » modulable + **12 catégories de recherche** | **Opérationnel et testé** | `HomeDashboardModel` (3 préréglages, 11 cartes réordonnables, pointage 5 prières, Hifz, Al-Faqih, Événements) + `UniversalLibrarySearch` (`FinalEnrichmentTest`) |
| Hadiths téléchargeables (10 collections) + 3 `SAMPLE_ONLY` + **filtres/favoris/partage** | **Opérationnel et compilé** | `HadithCatalog` + `HadithBrowserTab` (`Tous`/`Favoris`/`Sahih`/`Hasan`, copie/partage référencé) + pagination SQL 25/page |
| Al-Maktaba Al-Shamela MCP (`https://mcp.shamela.ws`) | **Opérationnel (parseur testé / live non testé sur appareil)** | `ShamelaMcpClient` (`shamela_find` / `shamela_open`), validation URL `https://` avant ouverture |
| Bibliothèque Universelle (SAF TXT/OpenITI/HTML/JSON/XML/EPUB/PDF) & Adhkar unifiés | **Opérationnel et testé** | `BookImporter` (anti-XXE, anti-Zip-Slip) + `IslamicCatalogExtras.allAdhkar` raccordé |
| Podcasts & Histoires islamiques (RSS 2.0 + Archive.org + Media3) | **Opérationnel et testé** | `PodcastRssParser` (anti-XXE, redirections HTTPS vérifiées) + `PodcastDownloadWorker` (`StatFs`, HTTP 206 `Content-Range`) |
| Encyclopédie `موسوعة الإسلام`, Outils (**Tasbih/Zakat Or-Argent/Tajwid**), **9 parcours Apprentissage** & **Compagnon persistant** | **Opérationnel et testé** | `EncyclopediaScreen`, `ZakatCalculator` (`FinalEnrichmentTest`), `ToolsScreens`, `LearningScreen`, `CompanionScreen` (`dailyTasksChecked` reset minuit) |
| IA Universelle multi-connexions + Keystore + Failover | **Opérationnel et testé** | `OpenAiCompatibleClient` + `IslamicAiAssistant` + `ApiKeyStore` testés via `AiUniversalClientTest` (5/5) |
| Sauvegarde/Restauration dual (`PRIMARY`/`SECONDARY`, SAF, SHA-256) | **Opérationnel et testé** | Transaction atomique, remapping collections, `BackupAndSecurityTest` (5/5), exclusions backup XML |
| Horaires de prière DST-safe, **50+ villes raccordées**, Qibla, Calendrier (**3 vues + export**) & Alarmes | **Opérationnel et testé** | `IslamicCatalogExtras.allCities` raccordé partout, `PrayerAndWorkerTest` (3/3), `IslamicCalendarScreen` |
| Base Room v5 non destructive & export de schéma | **Opérationnel et testé** | `exportSchema = true`, `5.json` généré, `RoomMigrationTest` (v1→v5 & v3→v5, 2/2) |
| CI GitHub Actions JDK 21, Robolectric & Corpus Coran | **Prêt localement / Synchro GitHub externe requise** | `.github/workflows/build-apk.yml` + `scripts/ensure_quran_assets.py` (**75/75** tests sur `14` suites, **0** erreur Lint / `76` avertissements, APK debug **32 258 105 octets** / SHA-256 `23aa06086b87f0cc356a2c6f18ad678b04c2eb160b7e058fb6768e6b3992e5d7`) |
| Vérification sur appareil physique Samsung Galaxy A05s | **En attente (externe)** | Aucun émulateur / ADB disponible dans le conteneur |
