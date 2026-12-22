# Audit des Bibliothèques Islamiques et Licences — Rafiq Islam V10

| Source | Adresse officielle | Contenu | Langues | Accès / API | Licence / Statut légal | Intégration réelle Rafiq V10 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Al-Quran Cloud / Tanzil** | https://alquran.cloud/ | Coran Uthmani (Hafs), Hamidullah (FR), Saheeh (EN), Tafsirs | AR, FR, EN | REST JSON | CC-BY Tanzil / Référence publique | **Hors ligne intégré** (`quran_hafs.json.gz`, FR, EN — 6 236 versets) + téléchargement Tafsirs |
| **fawazahmed0/quran-api (réf. KFGQPC)** | https://github.com/fawazahmed0/quran-api | Warsh, Qaloon, Shu'bah, Ad-Duri, As-Susi, Al-Bazzi, Qunbul | AR | CDN JSON | Référence religieuse publique / Open API | **Warsh intégré hors ligne** (6 236 versets) + 6 autres lectures téléchargeables |
| **fawazahmed0/hadith-api** | https://github.com/fawazahmed0/hadith-api | 10 collections classiques complètes (Bukhari, Muslim, Malik, Abu Dawud, Tirmidhi AR/EN, Nasa'i, Ibn Majah, Nawawi, Qudsi, Dehlawi) | AR, EN, FR (*sauf Tirmidhi*) | CDN JSON | Open Hadith API (éditions publiques documentées) | **10 collections téléchargeables** (`HADITH_PACK`) + navigateur SQL 25/page ; Riyad/Bulugh/Adab `SAMPLE_ONLY` |
| **Al-Maktaba Al-Shamela MCP** | https://mcp.shamela.ws/ | Recherche & consultation de pages en lecture seule (v8.1.0) | AR | **MCP `2025-03-26` JSON-RPC public** | Consultation individuelle lecture seule (pas de redistribution en bloc) | **Intégration live réelle** (`shamela_find` / `shamela_open`) + sauvegarde personnelle d'une page |
| **OpenITI** | https://openiti.org/ | Textes arabes prémodernes (`mARkdown`) | AR, FA | Archives GitHub/Zenodo | Open Access / CC selon fichier | Parseur natif `OpenITI mARkdown` via import local SAF |
| **Internet Archive** | https://archive.org/ | Numérisations DP/CC | AR, FR, EN | API métadonnées | Variable par document | Liens vérifiés + lecteur `PdfRenderer` basse mémoire |
| **Wikisource** | https://ar.wikisource.org/ | Textes classiques collaboratifs | AR, FR, EN | MediaWiki JSON / liens | CC BY-SA 4.0 / DP | Liens officiels + support import HTML/EPUB/TXT |
| **Islamic Network CDN** | https://cdn.islamic.network/ | Récitations audio MP3 (128 kbps, Hafs) | AR | HTTPS MP3 | Usage personnel / écoute | Streaming Media3 + WorkManager `Range` + SHA-256 local |

> **Note de transparence SHA-256 :** les empreintes SHA-256 affichées pour les fichiers téléchargés sont calculées localement après téléchargement pour détecter toute corruption locale ; elles ne constituent pas une signature cryptographique officielle des éditeurs distants.
