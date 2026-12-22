# CAHIER_DES_CHARGES.md — Rafiq Islam V7

## Périmètre validé et état d'avancement honnête

| Module | Exigence | État | Détails |
| :--- | :--- | :--- | :--- |
| Langues & RTL | AR / FR / EN sans redémarrage, RTL complet | **Terminé** | `AppStrings.kt` + `CompositionLocalProvider(LocalLayoutDirection)` |
| Thèmes | Clair / Sombre / Système / OLED / Contraste / Nuit chaude | **Terminé** | `Theme.kt` + `DataStore` |
| Coran interactif | Arabe Uthmani protégé, FR/EN, recherche, signets, notes, collections, Tajwid | **Terminé** | 114 sourates indexées, 12 sourates + Ayat al-Kursi préchargées hors ligne, reste téléchargeable via Al-Quran Cloud |
| Audio & récitateurs | Media3 background, 7 récitateurs, radio, vitesse, répétition, sommeil, offline | **Terminé** | `QuranAudioService` + `AudioPlayerController` |
| Tafsir | Al-Muyassar, Ibn Kathir, As-Sa'di, Al-Jalalayn séparés + métadonnées | **Terminé** | Identification claire auteur/édition/source |
| Bibliothèque Universelle | 14 catégories, Al-Shamela, OpenITI, Archive, Wikisource, Quranic Corpus | **Terminé (Catalogue + Import)** | Accès officiel `shamela.ws` + import local sécurisé (respect strict des droits) |
| Lecteur de livres intégré | RTL arabe, chapitres, recherche SQL, signets, reprise, PDF paginé | **Terminé** | `BookReaderScreen.kt` + `PdfRenderer` basse mémoire |
| Formats supportés | TXT, OpenITI mARkdown, HTML, JSON, XML, EPUB, PDF | **Terminé** | `BookImporter.kt` via SAF (`OpenDocument`) |
| Téléchargements | WorkManager, Wi-Fi seul, SHA-256, reprise HTTP `Range`, anti-doublon | **Terminé** | `DownloadWorker.kt` (`ExistingWorkPolicy.KEEP`) |
| Prières, Adhan & Qibla | Habous Maroc + 5 méthodes, toggles par prière, Fajr lendemain exact, boussole | **Terminé** | `PrayerTimeCalculator` + `PrayerAlarmScheduler` |
| Progression & Khatma | Déduplication des pages revisitées, reset quotidien à minuit, cycle Khatma | **Terminé** | `khatma_pages` Room v2 + `UserPreferences` |
| Assistant IA | Firebase AI Logic, multi-sources locales vérifiées, pastilles de citations | **Terminé** | Coran/Tafsir + Hadith + Articles + Bibliothèque locale |
| Room v2 | Migration non destructive `MIGRATION_1_2` | **Terminé** | `fallbackToDestructiveMigration` supprimé |
| CI GitHub Actions | SDK 37, Wrapper 9.3.1, Kotlin, tests unitaires, Lint, APK, SHA-256 | **Mis à jour** | À valider par un push sur `main` |

## Limites connues et transparentes
- **Al-Maktaba Al-Shamela :** pas d'API REST publique ouverte ; les éditions modernes annotées (*Tahqiq*) ne sont pas redistribuables librement. L'application fournit le catalogue officiel avec liens `shamela.ws` et l'import local de fichiers légalement obtenus.
- **Tests instrumentés sur appareil réel (Galaxy A05s) :** aucun émulateur ni ADB n'est disponible dans le conteneur cloud ; seuls les tests JVM/Robolectric, Lint et la validation statique/ZIP/aapt2 de l'APK y sont exécutables.
- **Téléchargement automatique de collections Shamela volumineuses :** volontairement désactivé pour respecter les droits d'auteur et la RAM/stockage des appareils 4 Go.
