# Registre des fonctionnalités — BISMILLAH (بسم الله)

Dernière vérification : **2026-12-23** · Suite de tests : **81 / 81 réussis** (`15` suites, `0` échec, `0` erreur, `0` ignoré) · Lint : **0 erreur** (`76` avertissements) · APK debug : **32 302 569 octets** (`30,81 Mo`) · SHA-256 : `1d08352ca85d8fe56e028acc2400d2fffcbb69e6ebe8d11c25e11ce08ae270f9`

| Fonctionnalité | Statut | Preuve / Détails |
|---|---|---|
| Identité officielle **BISMILLAH — بسم الله** | **Opérationnelle** | `strings.xml`, `metadata.json`, notifications, UI ; `applicationId = com.aistudio.rafiqislam.kqmwzp` préservé |
| Coran Hafs & Warsh 100 % hors ligne (114 / 6 236) | **Opérationnelle et testée** | `RafiqIntegrityTest` + `RafiqV9Test` + 4 assets vérifiés dans l'APK + `11` polices TTF |
| Appui long sur verset (`آية`) + `AyahStudySheet` 6 onglets + **comparaison 2 Tafsirs** | **Opérationnelle** | Mode Versets & Mushaf, sélecteur secondaire indépendant (`tafsir_compare_toggle`), cache `tafsir_cache` Room v5 |
| IA Universelle multi-connexions & Keystore chiffré | **Opérationnelle et testée** | `AiUniversalClientTest` (5/5) : découverte dynamique, HTTPS/anti-redirection, annulation coroutine, failover 429 vs 401, détection clé illisible |
| Sauvegardes indépendantes `PRIMARY`/`SECONDARY` & SAF | **Opérationnelle et testée** | `BackupAndSecurityTest` (5/5) : SHA-256 64-hex obligatoire, `db.withTransaction`, remapping IDs collections, aperçu avant écrasement, exclusions backup XML |
| Accueil « Ma journée » **préréglages / réorganisation / 5 prières / Hifz / Al-Faqih / Événements** | **Opérationnelle et testée** | `HomeDashboardModel` (`Minimaliste`, `Complète`, `Personnalisée`, ordre `▲/▼`, 11 cartes), pointage quotidien 5/5 persistant (`DAILY_PRAYERS_DATE`), `FinalEnrichmentTest` |
| **Compagnon Prophétique Autonome (`الرفيق النبوي`)** : 6 phases de la journée en temps réel, score d'émulation Sunnah, 12 Rawatib (Palais au Paradis), inspirations instantanées, rituels guidés (Sommeil/Vendredi) & raccourcis directs | **Opérationnelle et testée** | `PropheticCompanionModel.kt`, `CompanionScreen.kt`, `MainActivity.kt` avec `prayerTimes` astronomique, `PropheticCompanionTest` (6/6) |
| **Recherche Universelle 12 catégories** + routage direct | **Opérationnelle et testée** | `UniversalLibrarySearch` : ajout `ADHKAR`, `HADITH`, `RADIO`, `PODCAST`, `LEARNING_PATH` + normalisation arabe + routage vers l'écran dédié (`FinalEnrichmentTest`) |
| Grande Bibliothèque Universelle (SAF + Shamela MCP) & Adhkar unifiés | **Opérationnelle et testée** | Anti-XXE XML, anti-Zip-Slip EPUB, `PdfRenderer` basse RAM, `IslamicCatalogExtras.allAdhkar` raccordé dans `LibraryScreen` et `HomeScreen` |
| Hadiths : **filtres (`Tous`/`Favoris`/`Sahih`/`Hasan`), favoris, copie & partage référencés** | **Opérationnelle** | `HadithBrowserTab.kt` + persistance `favoriteHadithIds` DataStore |
| Podcasts & Histoires islamiques (RSS + Archive.org + hors ligne) | **Opérationnelle et testée** | Anti-XXE RSS, validation HTTPS sur redirections, WorkManager (`StatFs` + `Content-Range`), Media3, SRT/VTT |
| Encyclopédie `موسوعة الإسلام` (25 Prophètes, Compagnons, Histoire, Maroc, Batailles) | **Opérationnelle** | Compilé et corrigé (`EncyclopediaScreen.kt`) |
| Prières DST-safe, **50+ villes mondiales raccordées**, Habous Maroc, **suivi 5/5**, Qibla & Alarmes | **Opérationnelle et testée** | `IslamicCatalogExtras.allCities` raccordé partout (`RafiqViewModel`, `PrayerAndQiblaScreen`, `PrayerAlarmScheduler`, `HomeScreen`), `FinalEnrichmentTest` |
| Calendrier Hégirien (**3 vues** : Événements, 30 jours, Jeûnes + export/partage) | **Opérationnelle** | `IslamicCalendarScreen.kt` (Jours Blancs 13–15, lundis/jeudis, vendredi, mention tabulaire vs observation) |
| Outils enrichis : **Tasbih** (barre/dhikr perso/500), **Zakat** (multi-actifs Or/Argent + historique + partage), **Tajwid** (mini-quiz) | **Opérationnelle et testée** | `ZakatCalculator` (`FinalEnrichmentTest`), `ToolsScreens.kt` avec avertissement non-fatwa |
| Apprentissage enrichi (**5 onglets** : 9 parcours avec progression, Ablutions, Prière, Fiches, Quiz) | **Opérationnelle** | `LearningScreen.kt` + `completedLearningSteps` DataStore |
| Base Room v5 non destructive + schéma exporté `5.json` | **Opérationnelle et testée** | `RoomMigrationTest` (2/2) : migration complète v1→v5 et v3→v5 sans perte de données |
| CI Temurin JDK 21 + Robolectric API 36 + Release workflow | **Prête localement (externe)** | `.github/workflows/build-apk.yml` ; push via AI Studio requis |
| Vérification physique Samsung Galaxy A05s (Android 15, 4 Go RAM) | **En attente (externe)** | Aucun émulateur ni ADB dans ce conteneur cloud |
