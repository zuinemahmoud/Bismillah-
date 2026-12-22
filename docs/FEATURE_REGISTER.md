# Registre des Fonctionnalités — Rafiq Islam V7

| Fonctionnalité | État réel | Notes |
| :--- | :--- | :--- |
| Localisation AR (RTL) / FR / EN sans redémarrage | Terminé | `AppStrings.kt` |
| Thèmes Clair / Sombre / Système / OLED / Contraste / Nuit chaude | Terminé | Persisté dans DataStore |
| Coran 114 sourates / 6 236 versets référencés | Terminé | 12 sourates + Ayat al-Kursi préchargées ; reste via Al-Quran Cloud |
| Modes Mushaf & Interactif + traductions FR/EN simultanées | Terminé | Texte Uthmani protégé |
| Audio Media3 background, 7 récitateurs, radio, vitesse, répétition, sommeil | Terminé | Lecture hors ligne si MP3 téléchargé |
| Tafsir séparé (Al-Muyassar, Ibn Kathir, As-Sa'di, Al-Jalalayn) | Terminé | Attribution claire par auteur |
| Bibliothèque Islamique Universelle (14 catégories) | Terminé | `LibraryScreen` + `LibraryCatalog` |
| Intégration Al-Maktaba Al-Shamela | Catalogue + Liens officiels + Import local | Pas de redistribution non autorisée ; voir `docs/LIBRARIES_AND_LICENSES.md` |
| Support OpenITI mARkdown, EPUB, PDF, TXT, HTML, JSON, XML | Terminé | Via SAF (`OpenDocument`) + `BookImporter` |
| Lecteur de livres intégré (RTL, TOC, recherche SQL, signets, reprise, PDF paginé) | Terminé | Optimisé 4 Go RAM (`PdfRenderer`) |
| Téléchargements WorkManager (Wi-Fi, SHA-256, reprise `Range`, anti-doublon) | Terminé | `DownloadWorker` |
| Horaires prière Habous Maroc + 5 méthodes + Fajr lendemain exact | Terminé | `PrayerTimeCalculator` |
| Adhan indépendant par prière + canal Fajr + `BootReceiver` + Widget | Terminé | Garde `POST_NOTIFICATIONS` API 33+ |
| Boussole Qibla (`SensorManager`) + fallback sans capteur | Terminé | Calcul grand cercle exact |
| Suivi Khatma sans double comptage + reset quotidien minuit | Terminé | `khatma_pages` Room v2 + DataStore |
| Assistant IA documentaire multi-sources avec pastilles de citations | Terminé | Firebase AI Logic + App Check |
| Tests unitaires JVM/Robolectric | Terminé | Voir résultats dans le rapport final |
| Tests instrumentés sur appareil réel Samsung Galaxy A05s | Non exécutable en conteneur cloud | Aucun émulateur/ADB disponible ici |
