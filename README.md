# BISMILLAH — بسم الله

Application Android islamique complète, trilingue (**العربية RTL / Français / English**), conçue pour fonctionner hors ligne et en ligne, y compris sur des appareils Android modestes (4 Go de RAM, ex. Samsung Galaxy A05s Android 15).

- **Nom officiel :** BISMILLAH — بسم الله (anciennement Rafiq Islam)
- **Package ID (préservé) :** `com.aistudio.rafiqislam.kqmwzp`
- **Base de données locale :** Room `rafiq_islam.db` (**version 5**, migrations non destructives `MIGRATION_1_2` → `MIGRATION_4_5`)

## Nouveautés majeures intégrées

1. **Appui long sur un verset (`آية`) — Étude 6 onglets (`AyahStudySheet`)**
   - Accessible par **appui long** sur chaque verset (mode Versets et mode Mushaf) **et** par icône d'information (`Icons.Outlined.Info`, zone tactile accessible `48.dp`).
   - 6 onglets : **الآية (Verset)**, **التفسير (Tafsir multi-savants : Al-Muyassar, Al-Jalalayn, Ibn Kathir AR/EN, As-Sa'di, Al-Qurtubi, At-Tabari)**, **أسباب النزول (Circonstances de révélation authentifiées ou repli honnête « Aucune circonstance spécifique authentifiée… »)**, **السياق (Contexte précédent/suivant)**, **الفوائد (Enseignements + bouton « Explique-moi ce verset » branché à l'assistant IA réel)**, **المفردات (Lexique coranique vérifié)**.
   - Chargement à la demande HTTPS (`TafsirStudyClient`) + **cache hors ligne Room (`tafsir_cache`)**.

2. **Accueil « Ma journée » personnalisable & Quality of Life**
   - Barre de **Recherche Universelle AR/FR/EN** directement accessible en haut de l'accueil (tolérance aux diacritiques arabes / tashkeel, filtres par catégorie, **historique local persistant `recent_searches`**).
   - **Bouton Personnaliser** pour afficher/masquer chaque carte et réinitialiser par défaut (DataStore).
   - Carte **Reprendre l'écoute** (dernier podcast écouté, position exacte), carte **Découvrir aujourd'hui (Mot arabe du jour sourcé)**, et **espacement entre versets réglable**.

3. **Podcasts & Histoires islamiques (`PodcastsScreen`)**
   - Parseur RSS 2.0 XML protégé contre XXE + validation HTTPS + API JSON officielle **Internet Archive** + lecture Media3 + ±15s / vitesse / minuteur / file + téléchargement hors ligne WorkManager (reprise HTTP `Range`, Wi-Fi seul) + parseur SRT/VTT réel + filtre enfants.

4. **Encyclopédie de l'Islam (`موسوعة الإسلام`) & Grande Bibliothèque Universelle (`المكتبة الإسلامية الشاملة`)**
   - Les **25 Prophètes coraniques** complets (AR/FR/EN, références versets vérifiées), **Compagnons et Compagnes**, **Chronologie historique** (incluant **Maroc / Al-Qarawiyyin 859 EC** & Al-Andalus), **Batailles & Traités** (fourchettes sourcées / « Inconnu avec précision »).
   - **Registre central des sources & licences** (`SourceLicenseRegistry` / `docs/SOURCES_AND_LICENSES_REGISTRY.md`), **9 parcours d'apprentissage**, et **moteur de recherche universelle**.

5. **Thèmes (6 modes) & Rappels de prière / événements islamiques**
   - Clair, Sombre, Système, OLED noir, Contraste élevé, Nuit chaude + fond sombre au démarrage (`values-night/themes.xml`).
   - Rappels avant prière **indépendants par prière**, choix son/vibration, rappels d'événements islamiques (Ramadan, Suhur/Iftar, Aïd, Arafat/Achoura, jours blancs/lun-jeu), `DATE_CHANGED` & `BOOT_COMPLETED`.

6. **CI Temurin JDK 21 & Robolectric API 36**
   - `.github/workflows/build-apk.yml` migré vers **Temurin JDK 21** (sans supprimer aucun test `@Config(sdk = [36])`), garde-fous de toolchain (`docs/TOOLCHAIN_COMPATIBILITY.md`), et publication automatique de GitHub Release (`latest` + `build-<shortsha>`).

## Compilation & Tests (vérifiés localement)

- **Toolchain :** Temurin JDK `21.0.13.1` / Gradle Wrapper `9.3.1` / AGP `9.1.1` / Kotlin `2.4.21` / Robolectric `4.16.1` (API 36) / `minSdk = 24` / `compileSdk = 37` / `targetSdk = 37`
- **Tests (`:app:testDebugUnitTest`) :** **30 / 30 réussis** (0 échec, 0 erreur)
  - `BismillahMissionTest` : **10 / 10**
  - `ExampleRobolectricTest` : **1 / 1**
  - `ExampleUnitTest` : **1 / 1**
  - `RafiqIntegrityTest` : **7 / 7**
  - `RafiqV7Test` : **4 / 4**
  - `RafiqV9Test` : **7 / 7**
- **Lint (`:app:lintDebug`) :** **BUILD SUCCESSFUL**
- **APK debug local validé :** `app/build/outputs/apk/debug/app-debug.apk`
  - Taille : **36 275 696 octets** (~35 Mo)
  - Intégrité ZIP (`zipfile -t`) : **OK**
  - Package ID : `com.aistudio.rafiqislam.kqmwzp`
  - SHA-256 : `d7b9b09ffc4f712e049c45c6687f07fd96dfef48b79212fc0adbe89716b5f03c`

## Transparence sur les limites externes

- Ce conteneur cloud ne dispose **ni d'un dépôt `.git` ni d'identifiants GitHub (`gh`)** : utilisez le bouton **GitHub** d'AI Studio pour synchroniser ces modifications vers `zuinemahmoud/Bismillah-`, déclencher le workflow Actions JDK 21 et générer la Release téléchargeable.
- Aucun émulateur Android ni ADB n'est accessible ici : la vérification finale sur appareil physique (ex. Samsung Galaxy A05s / Android 15 / 4 Go RAM) reste à effectuer après installation de l'APK.
