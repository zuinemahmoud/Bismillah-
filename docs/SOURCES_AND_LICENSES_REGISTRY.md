# Registre central des sources, API et licences — BISMILLAH

Date d'audit : **2026-12-22**  
Source de vérité dans le code : `app/src/main/java/com/example/data/catalog/SourceLicenseRegistry.kt`

| ID | Nom | URL officielle | Catégorie d'accès | Statut | Licence / Droits | Cache hors ligne | Redistribution |
|---|---|---|---|---|---|---|---|
| `tanzil` | Tanzil Quran Text (Hafs Uthmani) | https://tanzil.net/ | Redistribuable | **VALIDÉ** | CC BY 3.0 (copie verbatim sans altération, attribution + lien) | Oui | Oui |
| `fawazahmed0_quran` | fawazahmed0/quran-api (commit `93e6f649...`) | https://github.com/fawazahmed0/quran-api | Téléchargeable libre | **VALIDÉ** | Dépôt Unlicense ; texte amont Complexe du Roi Fahd | Oui (Warsh sans pages officielles) | Oui |
| `translation_fr_hamidullah` | Traduction FR — Dr. M. Hamidullah | https://alquran.cloud/ | Droits distincts | **LIMITÉ** | Droits éditoriaux réservés (1959 Léturmy / éditions révisées Roi Fahd) — usage perso/éducatif uniquement | Oui | **Non** |
| `translation_en_sahih` | Traduction EN — Saheeh International | https://alquran.cloud/ | Droits distincts | **LIMITÉ** | Dar Abul-Qasim (1997) : copie verbatim, attribution + notification éditeur | Oui | **Non** |
| `quran_com` | Quran.com / Foundation API v4 | https://quran.com/ | API gratuite | **VALIDÉ** | ToS Quran Foundation (droits distincts par édition) | Oui | Non (dataset brut) |
| `quranenc` | QuranEnc | https://quranenc.com/ | API gratuite | **VALIDÉ** | Ouverte avec attribution obligatoire | Oui | Non |
| `alquran_cloud` | AlQuran Cloud & AlAdhan API | https://alquran.cloud/ | API gratuite | **VALIDÉ** | API publique gratuite | Oui | Non |
| `mp3quran` | MP3Quran.net | https://mp3quran.net/ | API gratuite | **VALIDÉ** | Écoute/téléchargement personnel avec attribution | Oui | Non |
| `sunnah_com` | Sunnah.com | https://sunnah.com/ | Consultation en ligne | **LIMITÉ** | Clé API requise ; droits distincts | Non | Non |
| `fawazahmed0_hadith` | fawazahmed0/hadith-api | https://github.com/fawazahmed0/hadith-api | Téléchargeable libre | **VALIDÉ** | Unlicense / code ouvert (vérifier traductions) | Oui | Non |
| `ahmedbaset_hadith_json` | AhmedBaset/hadith-json | https://github.com/AhmedBaset/hadith-json | Droits distincts | **VALIDÉ** | Code ISC ; droits distincts sur traductions EN | Oui | Non |
| `mhashim6_open_hadith` | mhashim6/Open-Hadith-Data | https://github.com/mhashim6/Open-Hadith-Data | Droits distincts | **À VÉRIFIER** | Licence à vérifier par recueil | Oui | Non |
| `sehalhussain_hadith_dua` | sehalhussain/Hadith-Dua-assets | https://github.com/sehalhussain/Hadith-Dua-assets | Droits distincts | **À VÉRIFIER** | Vérifier l'origine des traductions | Non | Non |
| `openiti` | OpenITI Corpus | https://openiti.org/ | Téléchargeable libre | **VALIDÉ** | CC BY-NC-SA 4.0 | Oui | Non |
| `shamela_mcp` | Al-Maktaba Al-Shamela MCP | https://shamela.ws/ | Consultation en ligne | **LIMITÉ** | MCP officiel lecture seule ; tahqiq protégés | Non | Non |
| `quran_nlp` | islamAndAi/QURAN-NLP | https://github.com/islamAndAi/QURAN-NLP | Droits distincts | **À VÉRIFIER** | Code Apache 2.0 ; données selon `sources.md` | Non | Non |
| `semantic_hadith_kg` | A-Kamran/SemanticHadithKG | https://github.com/A-Kamran/SemanticHadithKG | Téléchargeable libre | **VALIDÉ** | CC0 1.0 / CC BY 4.0 | Non | Oui |
| `islamic_library_data` | mohammed-2-5/islamic-library-data | https://github.com/mohammed-2-5/islamic-library-data | Droits distincts | **À VÉRIFIER** | Vérifier droits par ouvrage JSON | Oui | Non |
| `spa5k_tafsir_api` | spa5k/tafsir_api (CDN jsDelivr) | https://github.com/spa5k/tafsir_api | API gratuite (CDN) | **VALIDÉ** | Patrimoine classique ; droits distincts sur traductions EN | Oui (`tafsir_cache`) | Non |
| `internet_archive_audio` | Internet Archive Audio API | https://archive.org/ | API gratuite | **VALIDÉ** | Variable par item (Domaine public / CC) | Oui | Non |
| `rss_podcasts_official` | Flux RSS officiels | https://podcastindex.org/ | Consultation en ligne | **VALIDÉ** | Écoute personnelle conforme aux flux RSS | Oui | Non |
| `quran_android` | quran/quran_android | https://github.com/quran/quran_android | Code open source | **VALIDÉ** | Référence architecturale | Non | Non |
| `adhan_android` | batoulapps/adhan-android | https://github.com/batoulapps/adhan-android | Code open source | **VALIDÉ** | MIT | Oui | Oui |
| `yasser_ishamela` | YasserCherfaoui/iShamela | https://github.com/YasserCherfaoui/iShamela | Code open source | **VALIDÉ** | MIT (référence UX) | Non | Non |
| `warattil` | nresan/warattil | https://github.com/nresan/warattil | Code open source | **VALIDÉ** | MIT (référence lecture) | Non | Non |
| `mihrab_hq` | MihrabHQ/Mihrab | https://github.com/MihrabHQ/Mihrab | Code open source | **LIMITÉ** | AGPL-3.0 (aucun code copié) | Non | Non |
| `quranhub_android` | QuranHub/quranhub-android | https://github.com/QuranHub/quranhub-android | Code open source | **LIMITÉ** | GPL-3.0 (aucun code copié) | Non | Non |

## Règles de conformité appliquées
1. Aucun scraping non autorisé.
2. Aucune clé API ni secret codé en dur.
3. Aucune attribution inventée : les circonstances de révélation (`أسباب النزول`) non authentifiées affichent explicitement *« Aucune circonstance spécifique authentifiée identifiée dans les sources consultées »*.
4. Séparation stricte Hafs / Warsh : aucune pagination Hafs (604 pages Médine) n'est appliquée au corpus Warsh tant qu'une source officielle paginée Warsh n'est pas intégrée.
5. Vérification déterministe (`mtime=0`) et SHA-256 épinglés dans `scripts/ensure_quran_assets.py`.

## Corpus coraniques embarqués (`app/src/main/assets/`)

| Fichier | Édition & Source officielle | Licence / Attribution | Couverture vérifiée | Taille `.json.gz` | SHA-256 épinglé (`.json.gz`, `mtime=0`) |
|---|---|---|---|---|---|
| `quran_hafs.json.gz` | Tanzil `quran-uthmani` via Al-Quran Cloud (`https://api.alquran.cloud/v1/quran/quran-uthmani`) | CC BY 3.0 (Tanzil Project, verbatim, attribution + lien `https://tanzil.net`) | **114 sourates / 6 236 versets / 604 pages Médine** | `320 664` o | `f9f30ad7da8b74adccc99b5a28b942880749110faa3aaf3cb30ad6aec1da4132` |
| `quran_warsh.json.gz` | Complexe du Roi Fahd `ara-quranwarsh` via `fawazahmed0/quran-api@93e6f64925ae76273520d636fcaaf061129f2316` | Dépôt Unlicense ; texte amont Complexe du Roi Fahd (sans pages Warsh) | **114 sourates / 6 236 versets** | `319 593` o | `873b423e40c1a52b2ef258a27e1e5b563350b51904fb32aff97e518290fff095` |
| `quran_fr_hamidullah.json.gz` | Traduction Dr. Muhammad Hamidullah (`fr.hamidullah` via Al-Quran Cloud) | Droits distincts (usage perso/éducatif, pas de redistribution commerciale) | **6 236 versets** (1:1 → 114:6) | `299 097` o | `eb4c9b356d98203ed2748dbf211a6498cfad7031579c676335b93e1f3f578e6e` |
| `quran_en_sahih.json.gz` | Traduction Saheeh International (`en.sahih` via Al-Quran Cloud) | Dar Abul-Qasim (1997), verbatim + attribution + notification éditeur | **6 236 versets** (1:1 → 114:6) | `263 606` o | `60ea398a4099d63975f2e85363ac622672e4a2c528f15b53b05cc9d5271047bc` |
