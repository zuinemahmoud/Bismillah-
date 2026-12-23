# BISMILLAH — بسم الله

Application Android islamique complète, trilingue (**العربية RTL / Français / English**), conçue pour fonctionner hors ligne et en ligne, y compris sur des appareils Android modestes (4 Go de RAM, ex. Samsung Galaxy A05s Android 15).

- **Nom officiel :** BISMILLAH — بسم الله (anciennement Rafiq Islam)
- **Application ID (préservé) :** `com.aistudio.rafiqislam.kqmwzp`
- **Namespace Kotlin/R :** `com.example`
- **Base de données locale :** Room `rafiq_islam.db` (**version 5**, `exportSchema = true`, schéma exporté dans `app/schemas/com.example.data.local.RafiqDatabase/5.json`, migrations non destructives `MIGRATION_1_2` → `MIGRATION_4_5`)

## Modules principaux et état réel

1. **Coran intégral hors ligne (Hafs & Warsh — 114 sourates / 6 236 versets)**
   - Corpus embarqués (`quran_hafs.json.gz`, `quran_warsh.json.gz`, `quran_fr_hamidullah.json.gz`, `quran_en_sahih.json.gz`) chargés par lots de 500 lignes (`QuranAssetLoader`, compatible APK avec ou sans extension `.gz`).
   - **Mushaf paginé authentique Hafs (604 pages Médine, RTL `HorizontalPager`)** (`MushafPagerView`) avec chargement paresseux d'une page active (léger pour 4 Go RAM), entêtes de sourate/Basmala/Sajda, saut direct Page/Juz/Hizb, auto-suivi audio, traductions FR/EN et **masquage progressif Hifz (3 niveaux)** avec tap-to-reveal.
   - **Séparation stricte Hafs / Warsh :** aucune pagination Hafs n'est appliquée à Warsh (message honnête tant qu'une pagination officielle Warsh n'est pas disponible).
   - Appui long + icône Info (`48.dp`) ouvrant `AyahStudySheet` (6 onglets : Verset, Tafsir multi-savants + cache Room `tafsir_cache`, Asbab al-Nuzul sans fabrication, Contexte, Fawa'id + IA, Lexique).
   - Plein écran immersif Android 15 avec sélecteur d'orientation et `WindowInsetsControllerCompat`.
   - **4 palettes douces avec aperçu en direct** (**Vert doux**, **Orange doux**, **Bleu doux**, **Marron doux**) compatibles Clair/Sombre/Système/OLED/Contraste élevé/Chaleur nocturne + réinitialisation système en un geste (tous les contrastes vérifiés WCAG AA ≥ 4.5:1).

2. **IA Universelle configurable par l'utilisateur (`OpenAiCompatibleClient`, `ApiKeyStore`, `IslamicAiAssistant`)**
   - Multi-connexions illimitées compatibles OpenAI (`/chat/completions`, Ollama, LM Studio, OpenRouter, Gemini OpenAI-compatible ou Firebase Gemini optionnel).
   - Découverte dynamique des modèles (`/models`, `/v1/models`, `/api/tags`), sans catalogue figé.
   - Chiffrement matériel Android Keystore (`AES/GCM/NoPadding`), détection des clés corrompues/illisibles (`isKeyUnreadable`), blocage HTTP distant et redirections non-TLS, annulation coroutine native sur OkHttp, et basculement secours uniquement sur erreurs transitoires (`408`/`429`/`5xx`/réseau). Voir `docs/AI_CONFIGURATION_AND_SECURITY.md`.

3. **Grande Bibliothèque Universelle (`المكتبة الإسلامية الشاملة`), Hadiths, Encyclopédie (`موسوعة الإسلام`) & Podcasts**
   - Bibliothèque SAF (`TXT`, `OpenITI mARkdown`, `HTML`, `JSON`, `XML` anti-XXE, `EPUB` anti-Zip-Slip, `PDF` page par page).
   - 10 collections de Hadiths téléchargeables (`fawazahmed0/hadith-api`, pagination SQL 25/page) + 3 recueils `SAMPLE_ONLY` honnêtement étiquetés.
   - Al-Maktaba Al-Shamela MCP lecture seule (`https://mcp.shamela.ws`, `shamela_find` / `shamela_open`).
   - Podcasts & Histoires (RSS 2.0 XML anti-XXE + HTTPS strict, API Internet Archive, Media3, téléchargement WorkManager avec contrôle `StatFs` et reprise `Content-Range` HTTP 206).
   - Encyclopédie (25 Prophètes, Compagnons & Compagnes, Histoire & Maroc/Al-Qarawiyyin, Batailles & Traités) + Recherche Universelle (`recent_searches`).

4. **Prières, Qibla, Calendrier Hégirien & Sauvegarde chiffrée en intégrité (`BackupManager`)**
   - Calcul astronomique local résilient aux jours de changement d'heure (DST printemps/automne + passage après minuit sans clamp) avec **sélection de l'école Asr (`STANDARD` / `HANAFI`)**, `goAsync()` + coroutines IO dans `PrayerAlarmReceiver` / `BootReceiver` et thread dédié dans `PrayerWidgetProvider`.
   - **Boussole Qibla renforcée** : remapping d'axe `DisplayManager` (`ROTATION_0/90/180/270`), lissage exponentiel anti-scintillement et avertissement explicite avec relèvement° + distance km en l'absence de capteur.
   - Sauvegardes indépendantes `PRIMARY` & `SECONDARY` (interne + SAF) incluant thèmes/Mushaf/Asr, transaction Room atomique, remapping des IDs de collections, zéro export de clé API, inspection préalable + empreinte SHA-256 64-hex obligatoire, exclusion de `rafiq_ai_keystore_vault.xml` et `backups/` dans `backup_rules.xml` & `data_extraction_rules.xml`.

## Compilation, Audit & Vérifications locales

- **Toolchain :** Temurin JDK `21` · Gradle Wrapper `9.3.1` · AGP `9.1.1` · Kotlin `2.4.21` · Robolectric `4.16.1` (`@Config(sdk = [36])`) · `minSdk = 24` · `compileSdk/targetSdk = 37`
- **Corpus (`python3 scripts/ensure_quran_assets.py`) :** **4/4 OK**, déterministes (`mtime=0`), commit Warsh figé (`93e6f64925ae76273520d636fcaaf061129f2316`) et SHA-256 épinglés.
- **Tests (`./gradlew :app:testDebugUnitTest`) :** **53 / 53 réussis** (0 échec, 0 erreur, 0 ignoré)
  - `AiUniversalClientTest` (**5/5**), `BackupAndSecurityTest` (**5/5**), `BismillahMissionTest` (**11/11**), `ExampleRobolectricTest` (**1/1**), `ExampleUnitTest` (**1/1**), `GlobalAuditAndMissionTest` (**6/6**), `PrayerAndWorkerTest` (**3/3**), `RafiqIntegrityTest` (**7/7**), `RafiqV7Test` (**4/4**), `RafiqV9Test` (**8/8**), `RoomMigrationTest` (**2/2**).
- **Android Lint (`./gradlew :app:lintDebug`) :** **0 erreur** (`78` avertissements, `3` hints).
- **APK debug (`./gradlew :app:assembleDebug`) :** `app/build/outputs/apk/debug/app-debug.apk`
  - Taille : **34 014 291 octets** (~32,4 MiB) · Intégrité ZIP : **OK** · Signature Debug V2 vérifiée (`apksigner`)
  - SHA-256 : `356e87a1cddbba1986caeac2a5d38f87aa01f3a639a3e15a7a5ec4847ece81ef`
  - Tableau de bord complet d'audit : `docs/GLOBAL_AUDIT_REPORT.md`

## Transparence sur les limites externes

- Ce conteneur ne dispose **ni d'un dépôt `.git` ni d'identifiants GitHub (`gh`)** : utilisez l'action **GitHub** d'AI Studio pour synchroniser vers `zuinemahmoud/Bismillah-`, exécuter GitHub Actions (Temurin JDK 21) et publier l'APK.
- Aucun émulateur Android ni ADB n'est disponible ici : la validation finale sur appareil physique (Samsung Galaxy A05s / Android 15 / 4 Go RAM) reste à effectuer après installation de l'APK.
