# Audit des Bibliothèques Islamiques et Licences — BISMILLAH (بسم الله)

Dernière vérification : **2026-12-22**

| Source | Adresse officielle | Contenu | Langues | Accès / API | Licence / Statut légal | Intégration réelle dans BISMILLAH |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Tanzil Quran Text** | https://tanzil.net/ | Coran Uthmani (Hafs), base textuelle | AR | Texte embarqué | **CC BY 3.0** (attribution obligatoire, texte intact) | **Hors ligne intégré** (`quran_hafs.json.gz`, 114 / 6 236) avec attribution explicite `Tanzil (CC BY 3.0)` |
| **Al-Quran Cloud** | https://alquran.cloud/ | Hamidullah (`fr.hamidullah`), Saheeh (`en.sahih`), éditions Tafsir & API | AR, FR, EN | REST JSON / corpus embarqué | Éditions documentées / API publique | **FR & EN intégrés hors ligne** (6 236 chacun) + Tafsirs à la demande |
| **fawazahmed0/quran-api** | https://github.com/fawazahmed0/quran-api | Warsh, Qaloon, Shu'bah, Ad-Duri, As-Susi, Al-Bazzi, Qunbul | AR | CDN JSON (`jsDelivr`) | API ouverte (vérification d'édition par riwaya) | **Warsh intégré hors ligne** (6 236) + 6 autres lectures téléchargeables |
| **fawazahmed0/hadith-api** | https://github.com/fawazahmed0/hadith-api | 10 collections classiques complètes (Bukhari, Muslim, Malik, Abu Dawud, Tirmidhi AR/EN, Nasa'i, Ibn Majah, Nawawi, Qudsi, Dehlawi) | AR, EN, FR (*sauf Tirmidhi*) | CDN JSON | Unlicense / code ouvert (éditions publiques documentées) | **10 collections téléchargeables** (`HADITH_PACK`) + navigateur SQL 25/page ; Riyad/Bulugh/Adab `SAMPLE_ONLY` |
| **spa5k/tafsir_api** | https://github.com/spa5k/tafsir_api | Al-Muyassar, Al-Jalalayn, Ibn Kathir, As-Sa'di, Al-Qurtubi, At-Tabari | AR, EN | CDN JSON (`jsDelivr`) | Patrimoine classique / droits distincts EN | Chargement à la demande (`TafsirStudyClient`) + cache Room `tafsir_cache` |
| **Al-Maktaba Al-Shamela MCP** | https://mcp.shamela.ws/ | Recherche & consultation de pages en lecture seule | AR | **MCP `2025-03-26` JSON-RPC public** | Consultation individuelle lecture seule | **Intégration live réelle** (`shamela_find` / `shamela_open`) + validation schéma URL `https://` |
| **OpenITI** | https://openiti.org/ | Textes arabes prémodernes (`mARkdown`) | AR, FA | Archives GitHub/Zenodo / import local | **CC BY-NC-SA 4.0** | Parseur natif `OpenITI mARkdown` via import local SAF |
| **Internet Archive** | https://archive.org/ | Ouvrages & collections audio publiques | AR, FR, EN | API JSON officielle (`advancedsearch.php`, `metadata`) | Variable par item (Domaine public / CC) | Recherche audio podcasts/histoires + liens vérifiés + lecteur `PdfRenderer` basse mémoire |
| **Wikisource** | https://ar.wikisource.org/ | Textes classiques collaboratifs | AR, FR, EN | MediaWiki JSON / liens | CC BY-SA 4.0 / DP | Liens officiels vérifiés + support import HTML/EPUB/TXT |
| **Islamic Network CDN** | https://cdn.islamic.network/ | Récitations audio MP3 (128 kbps, Hafs) | AR | HTTPS MP3 | Usage personnel / écoute | Streaming Media3 + WorkManager (`Range` + vérif `Content-Range` + `StatFs` + SHA-256 local) |

> **Note de transparence SHA-256 :** les empreintes SHA-256 des téléchargements média et packs sont calculées localement pour détecter toute corruption ; les sauvegardes JSON intègrent une empreinte SHA-256 vérifiée obligatoirement (64 hex) avant toute restauration.
