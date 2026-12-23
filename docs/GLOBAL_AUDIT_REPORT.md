# Tableau de bord d'audit global — BISMILLAH (`com.aistudio.rafiqislam.kqmwzp`)

Date : **2026-12-22** · Appareil de référence : **Samsung Galaxy A05s, Android 15, 4 Go RAM** · Base Room : **v5** (inchangée, aucune migration destructive).

## Résultats de vérification locale (exécutés et vérifiés)

| Vérification | Commande / Outil | Résultat |
|---|---|---|
| Corpus coraniques & SHA-256 | `python3 scripts/ensure_quran_assets.py` | **4/4 OK** (`mtime=0`, 114 sourates, 6 236 versets, empreintes épinglées) |
| Compilation Kotlin | `./gradlew :app:compileDebugKotlin` | **BUILD SUCCESSFUL** (0 erreur) |
| Tests unitaires & Robolectric | `./gradlew :app:testDebugUnitTest` | **53 / 53 réussis** (0 échec, 0 erreur, 0 ignoré) |
| Android Lint | `./gradlew :app:lintDebug` | **0 erreur**, `78` warnings, `3` hints |
| APK Debug | `./gradlew :app:assembleDebug` | **`34 014 291` octets** · ZIP **OK** · Signature V2 vérifiée |
| SHA-256 APK | `sha256` | `356e87a1cddbba1986caeac2a5d38f87aa01f3a639a3e15a7a5ec4847ece81ef` |
| Identité APK (`aapt2`) | `dump badging` | `com.aistudio.rafiqislam.kqmwzp` · `versionCode=1` · `versionName=1.0` · `minSdk=24` · `targetSdk=37` |
| Corpus embarqués dans l'APK | `zipfile` | `assets/quran_hafs.json`, `quran_warsh.json`, `quran_fr_hamidullah.json`, `quran_en_sahih.json` (décompressés par AAPT2) |

## Tableau de bord par module

| Module | Fonctionnalité | État constaté | Défaut identifié | Gravité | Correction réalisée | Test associé | Reste à tester sur Galaxy A05s (Android 15) |
|---|---|---|---|---|---|---|---|
| Thèmes & Accessibilité | 4 palettes douces + Light/Dark/OLED/Contraste/Chaleur | Une seule palette verte + couleurs figées dans 6 écrans | Palette unique & hex en dur hors `ui/theme/` | P2 | `ThemePalette` (Vert/Orange/Bleu/Marron doux), aperçus en direct 2×2, bouton « Revenir au thème système », nettoyage de **tous** les hex en dur hors `ui/theme/` | `GlobalAuditAndMissionTest.allFourSoftPalettesMeetWcagAaAndStayDistinct` (WCAG ≥ 4.5:1) | Rendu réel écran PLS LCD & mode contraste élevé Android 15 |
| Coran — Mushaf | Lecture paginée Médine (Hafs) | Mode interactif liste uniquement | Pas de pagination RTL page par page | P1 | `MushafPagerView` RTL (`HorizontalPager`, 604 pages Hafs réelles, `beyondViewportPageCount = 0`), saut Page/Juz/Hizb, entêtes sourate/Basmala/Sajda, auto-suivi audio | `GlobalAuditAndMissionTest.mushaf604PagesCoverAll6236AyahsWithNoGapsAndKeepWarshSeparate` | Fluidité de balayage RTL et consommation RAM sur 4 Go |
| Coran — Riwayat (Warsh) | Séparation stricte Hafs / Warsh | Corpus Warsh séparé sans métadonnées de pages | Risque d'appliquer la pagination Hafs à Warsh | P1 | Avertissement explicite en mode Mushaf pour non-Hafs : aucune pagination Hafs empruntée, lecture complète par sourate préservée | `mushaf604Pages...` + `RafiqV9Test` | Vérification visuelle d'un verset long Warsh + police arabe |
| Coran — Hifz | Masquage progressif pour mémorisation | Masquage absent en mode paginé | Impossible de tester la récitation page par page | P2 | `maskAyahForHifz(text, 0/1/2)` (complet → 2 premiers mots → masqué) + tap-to-reveal et lecture audio par verset | `GlobalAuditAndMissionTest.hifzMaskingSupportsThreeProgressiveLevels` | Ergonomie du tap-to-reveal sur une main |
| Coran — Tajwid | Guide et coloration | Heuristique simplifiée présentée sans nuance | Risque de sur-promesse pédagogique | P2 | Encadré de transparence pédagogique dans `TajwidGuideScreen` distinguant heuristiques automatisées et règles complètes | Compilation + revue manuelle | Lisibilité des couleurs Tajwid sur les 4 palettes |
| Prières & Adhan | Calcul horaire + changements d'heure (DST) | Décalage possible d'1 h lors du passage DST / `runBlocking` sur main thread | Bug DST + risque ANR dans `PrayerAlarmReceiver` / `BootReceiver` / `PrayerWidgetProvider` | **P0** | Calcul calendrier horaire local propre (`modMin` / `extraDays` sans clamp 23:xx), école Asr `STANDARD`/`HANAFI`, `goAsync()` + coroutine IO / thread dédié | `GlobalAuditAndMissionTest.prayerTimesHandleDstTransitionsAndHanafiAsrWithoutHourShift` | Déclenchement réel Doze / alarmes exactes / redémarrage |
| Qibla & Boussole | Cap géographique + capteurs | Rotation écran non gérée + aucun fallback sans magnétomètre | Flèche instable ou figée sur certains téléphones | P1 | Remapping d'axe `DisplayManager` (`ROTATION_0/90/180/270`), lissage exponentiel arc court (`0.18f`), bandeau d'alerte + angle°/distance km si capteur absent | Compilation + revue | Calibration magnétomètre et rotation paysage |
| Sauvegarde & Restauration | Export/Import `PRIMARY`/`SECONDARY` | Nouveaux réglages thème/Mushaf/Asr absents de l'export | Perte partielle des préférences après restauration | P1 | Ajout de `themePalette`, `highContrast`, `nightComfortWarmth`, `mushafModeEnabled`, `asrJuristic` dans `BackupManager` + `UserPreferencesRepository` (zéro clé API) | `GlobalAuditAndMissionTest.backupRoundTripPreservesNewPreferencesRejectsTamperingAndExcludesSecrets` | Export/Import SAF vers Google Drive / stockage interne |
| Corpus & Licences | Reproductibilité & honnêteté juridique | URL `@1` mutable + licences fusionnées | Dérive amont possible & droits `fr.hamidullah`/`en.sahih` sur-simplifiés | P1 | Commit figé `93e6f64925ae76273520d636fcaaf061129f2316`, `mtime=0`, SHA-256 épinglés dans `scripts/ensure_quran_assets.py`, entrées distinctes dans `SourceLicenseRegistry` | `GlobalAuditAndMissionTest.bundledQuranCorporaMatchPinnedSha256AndLicenseRegistryIsHonest` | Vérifier la reproductibilité dans GitHub Actions CI |
| Sécurité & Manifest | Keystore, TLS, backups cloud | Audité et sain | Aucun défaut P0/P1 trouvé | OK | Confirmé : `usesCleartextTraffic=false`, `ApiKeyStore` AES-256/GCM, `OpenAiCompatibleClient` HTTPS + cap 4 Mo, `backup_rules.xml` & `data_extraction_rules.xml` excluent coffre & `backups/` | `BackupAndSecurityTest` (5/5) + `AiUniversalClientTest` (5/5) | Vérification après backup Google One |
| Bibliothèque / Hadith / Encyclopédie / Podcasts / Recherche / IA | Modules existants | Fonctionnels, préservés intégralement | 3 recueils Hadiths marqués `SAMPLE_ONLY` (étiquetage honnête conservé) | P3 | Préservés sans régression ; aucune suppression ni fausse donnée ajoutée | `BismillahMissionTest` (11/11), `RafiqIntegrityTest` (7/7), `RafiqV7Test` (4/4), `RoomMigrationTest` (2/2) | Test réseau réel (Wi-Fi / 4G), téléchargement hors ligne et lecteur Media3 |

## Limites connues et honnêtes
- **Pagination officielle Warsh :** indisponible dans `ara-quranwarsh.json` ; aucune correspondance Hafs n'est fabriquée.
- **Droits de redistribution commerciale des traductions (`fr.hamidullah`, `en.sahih`) :** marqués `LIMITÉ` (`allowRedistribution = false`).
- **Git / GitHub Actions / Émulateur :** ce conteneur cloud ne possède ni `.git`, ni `gh`, ni émulateur Android/ADB. Le push vers `zuinemahmoud/Bismillah-`, l'exécution CI distante et les tests manuels sur **Samsung Galaxy A05s (Android 15)** restent à faire via le bouton **GitHub** d'AI Studio.
