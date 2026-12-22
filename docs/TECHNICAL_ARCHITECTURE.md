# Architecture Technique — Rafiq Islam V10

## Couches et persistance Room (`rafiq_islam.db`, **v3**)
- **v1 préservé** : `surahs`, `ayahs`, `bookmarks`, `notes`, `collections`, `collection_items`, `reading_history`, `memorization_progress`, `downloads`, `correction_reports`.
- **v2 (`MIGRATION_1_2`)** : `library_books`, `library_chapters`, `library_bookmarks`, `library_progress`, `khatma_pages`.
- **v3 (`MIGRATION_2_3`, non destructive)** :
  - `riwaya_ayahs` (stockage strictement séparé des transmissions coraniques : Hafs, Warsh, Qaloon, etc.).
  - `hadith_entries` + `hadith_collection_meta` (collections complètes téléchargées, requêtes SQL paginées `LIMIT 25 OFFSET ...`).
  - `backup_snapshots` (historique et empreintes SHA-256 des emplacements `PRIMARY` et `SECONDARY`).

## Sécurité et gestion des secrets
- **Android Keystore (`ApiKeyStore`)** : chiffrement matériel `AES/GCM/NoPadding` des clés API utilisateur dans `rafiq_ai_keystore_vault`. Aperçu masqué uniquement dans l'UI. Jamais de clé dans DataStore, les logs ou les sauvegardes.
- **Validation URL (`OpenAiCompatibleClient`)** : HTTPS obligatoire pour tout serveur distant ; HTTP accepté uniquement pour hôtes locaux (`localhost`, `127.0.0.1`, `192.168.*`, `10.*`).
- **Failover IA strict** : basculement automatique vers l'API de secours uniquement sur erreurs temporaires (`408`, `429`, `500`, `502`, `503`, `504`, réseau, délai), jamais sur erreurs de configuration (`400`, `401`, `403`, `404`).
- **Intégrité des sauvegardes (`BackupManager`)** : empreinte **SHA-256** intégrée dans l'enveloppe JSON et vérifiée avant toute restauration.
- **Zero-permission storage** : `OpenDocument` / `CreateDocument` (SAF) pour les livres locaux et les sauvegardes.

## Optimisation appareils modestes (4 Go RAM / Galaxy A05s)
- Assets Coran compressés en `.json.gz` (**1,2 Mo total** pour Hafs + Warsh + FR + EN).
- Insertions Room par lots de **500 lignes** (`QuranAssetLoader` et `DownloadWorker`).
- Pagination SQL des Hadiths (**25 entrées par page**) et rendu PDF page par page (`PdfRenderer` + `bitmap.recycle()`).
