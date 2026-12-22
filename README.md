# Rafiq Islam — رفيق المسلم (V7)

Application Android complète, trilingue (**العربية RTL / Français / English**), conçue pour accompagner les musulmans au quotidien hors ligne et en ligne, y compris sur des appareils Android modestes (4 Go de RAM, ex. Samsung Galaxy A05s).

## Fonctionnalités principales

- **Coran interactif** : texte arabe Uthmani protégé (114 sourates / 6 236 versets référencés), modes Mushaf et Interactif, traductions FR/EN activables simultanément, recherche par texte ou référence (`2:255`), signets, notes, collections, guide Tajwid, reprise automatique et suivi de Khatma **sans double comptage**.
- **Audio & récitateurs (Media3 ExoPlayer)** : 7 récitateurs documentés, radio coranique en direct, vitesse réglable, répétition, minuterie de sommeil, lecture en arrière-plan (`MediaSessionService`), mini-lecteur persistant et écoute hors ligne.
- **Tafsir comparé** : Al-Muyassar, Ibn Kathir, As-Sa'di, Al-Jalalayn (et fiches At-Tabari, Al-Qurtubi, Al-Baghawi), chaque auteur clairement séparé et identifié.
- **Bibliothèque Islamique Universelle (Nouveau V7)** :
  - **14 catégories** normalisées.
  - **Registre juridique et technique** des sources : **Al-Maktaba Al-Shamela** (`shamela.ws` / MCP lecture seule `mcp.shamela.ws`), **OpenITI** (`mARkdown`), **Internet Archive**, **Wikisource**, **Quranic Arabic Corpus**, et classiques libres préchargés.
  - **Lecteur intégré** (RTL arabe / LTR, police & taille réglables, mode nuit chaude / OLED, table des matières, recherche plein texte SQL paginée, signets, reprise automatique, durée de lecture, suppression locale).
  - **Import local sans permission de stockage large** (`ActivityResultContracts.OpenDocument`) : `TXT`, `OpenITI mARkdown`, `HTML` (texte assaini), `JSON`, `XML` (protection XXE), `EPUB` (protection Zip Slip + plafond 25 Mo), et `PDF` (rendu page par page via `PdfRenderer` adapté à 4 Go de RAM).
- **Horaires de prière, Adhan & Qibla** : méthode Maroc (Ministère des Habous) par défaut + MWL / Umm al-Qura / Égypte / ISNA / Karachi, calcul exact du Fajr du lendemain après Isha, toggles Adhan **indépendants par prière**, canal Fajr dédié, `BootReceiver`, widget écran d'accueil et boussole Qibla.
- **Assistant documentaire islamique (Firebase AI Logic)** : recherche multi-sources préalable (Coran/Tafsir, Hadith, Articles scientifiques, Bibliothèque locale), pastilles de citations vérifiables sous chaque réponse, et interdiction absolue d'inventer des versets ou fatwas. Désactivable par l'utilisateur.
- **Thèmes & accessibilité** : Clair, Sombre, Système, Noir OLED, contraste élevé, confort nocturne, polices arabes embarquées (`Amiri`, `Scheherazade New`, `Noto Naskh Arabic`).

## Compilation & Installation

### Prérequis
- **JDK 17** (CI) / JDK 17–21 (local)
- **Gradle Wrapper `9.3.1`** (fourni : `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`)
- **Android SDK API 37** (`compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`)

### Commandes
```bash
chmod +x gradlew
./gradlew --version
./gradlew :app:compileDebugKotlin --no-daemon
./gradlew :app:testDebugUnitTest --no-daemon
./gradlew :app:lintDebug --no-daemon
./gradlew :app:assembleDebug --no-daemon --stacktrace
```

L'APK debug généré est situé à : `app/build/outputs/apk/debug/app-debug.apk` (`applicationId = com.aistudio.rafiqislam.kqmwzp`).

## Documentation complète
- `AI_CONTEXT.md` : contexte technique pour les mainteneurs.
- `CAHIER_DES_CHARGES.md` : périmètre fonctionnel V7 et statut réel.
- `docs/TECHNICAL_ARCHITECTURE.md` : Room v2 (`MIGRATION_1_2`), DataStore, WorkManager, Media3, 4 Go RAM.
- `docs/LIBRARIES_AND_LICENSES.md` : audit technique & juridique de Shamela, OpenITI, Archive, Wikisource, Quranic Arabic Corpus.
- `docs/BUG_REGISTER.md` : bugs détectés et corrigés.
- `docs/FEATURE_REGISTER.md` : statut honnête des fonctionnalités (terminées / partielles / externes).
- `docs/CI_APK_BUILD.md` : historique et pipeline GitHub Actions.
