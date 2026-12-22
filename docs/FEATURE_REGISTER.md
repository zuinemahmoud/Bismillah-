# Registre des fonctionnalités — BISMILLAH (بسم الله)

Dernière vérification : **2026-12-21** · Suite de tests : **30 / 30 réussis** · APK debug : **36 275 696 octets** · SHA-256 : `d7b9b09ffc4f712e049c45c6687f07fd96dfef48b79212fc0adbe89716b5f03c`

| Fonctionnalité | Statut | Preuve / Détails |
|---|---|---|
| Renommage officiel **BISMILLAH — بسم الله** | **Opérationnelle** | `strings.xml`, `metadata.json`, notifications, UI ; `applicationId = com.aistudio.rafiqislam.kqmwzp` préservé |
| Coran Hafs & Warsh 100 % hors ligne (114 / 6 236) | **Opérationnelle** | `RafiqIntegrityTest` + `RafiqV9Test` |
| Appui long sur verset (`آية`) + icône Info (`AyahStudySheet` 6 onglets) | **Opérationnelle** | Mode Versets & Mushaf, `tafsir_cache` Room V5, 7 éditions via `TafsirStudyClient`, anti-invention `AsbabAlNuzulCatalog`, bouton IA réel (`IslamicAiAssistant`) |
| Accueil « Ma journée » personnalisable | **Opérationnelle** | Barre Recherche Universelle + bouton `Tune` + persistance DataStore (`homeShow*`) + Mot du jour + Dernier podcast |
| Recherche universelle AR/FR/EN + historique local | **Opérationnelle** | Normalisation tashkeel (`UniversalLibrarySearch`), filtres, `recent_searches` Room V5 |
| Podcasts & Histoires islamiques (RSS + Archive.org + hors ligne) | **Opérationnelle** | Parseur XML XXE-safe, WorkManager HTTP `Range`, Media3, SRT/VTT |
| Encyclopédie `موسوعة الإسلام` (25 prophètes, compagnons, histoire, Maroc/Al-Qarawiyyin, batailles) | **Opérationnelle** | `EncyclopediaProphetsData`, `EncyclopediaCompanionsData`, `EncyclopediaHistoryData` |
| Registre sources/licences & 9 parcours d'apprentissage | **Opérationnelle** | `SourceLicenseRegistry`, `UniversalLibrarySheet`, `docs/SOURCES_AND_LICENSES_REGISTRY.md` |
| 6 thèmes + fond sombre au démarrage | **Opérationnelle** | `resolveThemePalette`, `values-night/themes.xml` |
| Rappels pré-prière indépendants & événements islamiques | **Opérationnelle** | `PrayerAlarmScheduler`, `DATE_CHANGED` & `BOOT_COMPLETED` |
| CI Temurin JDK 21 + Robolectric API 36 + Release workflow | **Partielle (externe)** | `.github/workflows/build-apk.yml` prêt et validé localement sous JDK 21 ; push/exécution distante en attente de synchro GitHub |
| Vérification physique Samsung Galaxy A05s (Android 15, 4 Go RAM) | **En attente (externe)** | Aucun émulateur ni ADB dans ce conteneur cloud |
| Cartes historiques interactives & corpus complet multi-milliers de compagnons | **Partielle** | Architecture extensible prête ; non embarquées en bloc pour préserver les licences et la RAM |
