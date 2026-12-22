# Registre des fonctionnalités — BISMILLAH (بسم الله)

Dernière vérification : **2026-12-22** · Suite de tests : **47 / 47 réussis** (`0` échec, `0` erreur) · Lint : **0 erreur** · APK debug : **33 915 555 octets** · SHA-256 : `1589e6a50cef4d627bfc64d457f25bb076f39633c3d44035f4b83b60aa86f3ec`

| Fonctionnalité | Statut | Preuve / Détails |
|---|---|---|
| Identité officielle **BISMILLAH — بسم الله** | **Opérationnelle** | `strings.xml`, `metadata.json`, notifications, UI ; `applicationId = com.aistudio.rafiqislam.kqmwzp` préservé |
| Coran Hafs & Warsh 100 % hors ligne (114 / 6 236) | **Opérationnelle et testée** | `RafiqIntegrityTest` (7/7) + `RafiqV9Test` (8/8) + lecture `.json`/`.json.gz` |
| Appui long sur verset (`آية`) + icône Info (`AyahStudySheet` 6 onglets) | **Opérationnelle** | Mode Versets & Mushaf, `tafsir_cache` Room v5, `TafsirStudyClient`, `AsbabAlNuzulCatalog`, bouton IA |
| IA Universelle multi-connexions & Keystore chiffré | **Opérationnelle et testée** | `AiUniversalClientTest` (5/5) : découverte dynamique, HTTPS/anti-redirection, annulation coroutine, failover 429 vs 401, détection clé illisible |
| Sauvegardes indépendantes `PRIMARY`/`SECONDARY` & SAF | **Opérationnelle et testée** | `BackupAndSecurityTest` (5/5) : SHA-256 64-hex obligatoire, `db.withTransaction`, remapping IDs collections, aperçu avant écrasement, exclusions backup XML |
| Accueil « Ma journée » personnalisable + Recherche Universelle | **Opérationnelle** | Normalisation tashkeel, filtres, `recent_searches` Room v5, personnalisation DataStore |
| Grande Bibliothèque Universelle (SAF + Shamela MCP) | **Opérationnelle et testée** | Anti-XXE XML, anti-Zip-Slip EPUB, `PdfRenderer` basse RAM, garde URL `http(s)://`, `ShamelaMcpClient` |
| Podcasts & Histoires islamiques (RSS + Archive.org + hors ligne) | **Opérationnelle et testée** | Anti-XXE RSS, validation HTTPS sur redirections, WorkManager (`StatFs` + `Content-Range`), Media3, SRT/VTT |
| Encyclopédie `موسوعة الإسلام` (25 Prophètes, Compagnons, Histoire, Maroc, Batailles) | **Opérationnelle** | Compilé et corrigé (`EncyclopediaScreen.kt`) |
| Prières DST-safe, Habous Maroc, Qibla, Calendrier Hégirien & Alarmes | **Opérationnelle et testée** | `PrayerAndWorkerTest` (3/3) : midi civil DST, marges Habous, Qibla, `BootReceiver`, widget |
| Base Room v5 non destructive + schéma exporté `5.json` | **Opérationnelle et testée** | `RoomMigrationTest` (2/2) : migration complète v1→v5 et v3→v5 sans perte de données |
| CI Temurin JDK 21 + Robolectric API 36 + Release workflow | **Prête localement (externe)** | `.github/workflows/build-apk.yml` (décodage keystore, `apksigner verify`, release rolling sans suppression préalable) ; push via AI Studio requis |
| Vérification physique Samsung Galaxy A05s (Android 15, 4 Go RAM) | **En attente (externe)** | Aucun émulateur ni ADB dans ce conteneur cloud |
