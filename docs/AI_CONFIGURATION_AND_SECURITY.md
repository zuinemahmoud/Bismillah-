# Configuration IA Universelle & Sécurité des Clés — BISMILLAH (بسم الله)

## 1. Architecture multi-fournisseurs sans verrouillage éditeur

L'assistant documentaire de BISMILLAH (`IslamicAiAssistant`) permet à l'utilisateur de configurer librement autant de connexions IA qu'il le souhaite (`OpenAiCompatibleClient` + `UserPreferencesRepository`) :

- **Fournisseurs compatibles OpenAI :** tout serveur compatible (`/chat/completions`), qu'il soit distant (HTTPS obligatoire) ou local (Ollama, LM Studio, vLLM, LocalAI sur `localhost`, `127.0.0.1`, `192.168.*` ou `10.*`).
- **Gemini via Firebase AI Logic (optionnel) :** utilisable sans saisie de clé locale lorsque le projet Firebase est configuré (`AiProviderType.FIREBASE_GEMINI`), jamais imposé comme fournisseur unique.
- **Découverte dynamique des modèles :** interrogation réelle des endpoints `/models`, `/v1/models` et `/api/tags`, avec bascule automatique sur saisie manuelle si le serveur renvoie `404`/`405`/`501`. Aucune liste figée ni fournisseur imposé.

## 2. Stockage matériel et cycle de vie des clés (`ApiKeyStore`)

- Chaque clé API est associée à un identifiant de connexion unique (`slot`) et chiffrée en **AES-256/GCM (`AES/GCM/NoPadding`)** via **Android Keystore** avant stockage dans `rafiq_ai_keystore_vault.xml`.
- Les préférences DataStore (`aiConnectionsJson`) et l'UI ne manipulent jamais les clés en clair ni les masques persistants (`ApiKeyStore.getMaskedPreview()` calcule le masque à la volée).
- `hasApiKey(slot)` délègue désormais à `hasReadableApiKey(slot)` : si le texte chiffré existe mais ne peut plus être déchiffré par le Keystore (ex. restauration d'appareil ou changement matériel), `isKeyUnreadable(slot)` passe à `true` et affiche un badge d'alerte explicite dans **Paramètres → Intelligence artificielle**.
- `res/xml/backup_rules.xml` et `res/xml/data_extraction_rules.xml` excluent `rafiq_ai_keystore_vault.xml` de toute sauvegarde Android AutoBackup ou transfert d'appareil.
- `BackupManager` n'exporte **aucune** clé API dans les sauvegardes JSON (`containsApiKeys = false`), ni ne les modifie lors d'une restauration.

## 3. Garanties réseau et règles de basculement (Failover)

- **HTTPS strict à distance :** `validateBaseUrl()` et `validateEndpointUrl()` refusent `http://` pour tout hôte non local ainsi que tout autre schéma (`file://`, `ftp://`, etc.).
- **Blocage des redirections non sécurisées :** `OkHttpClient` est configuré avec `.followSslRedirects(false)` et un intercepteur réseau qui rejette toute redirection vers un hôte distant en HTTP clair.
- **Gestion des ressources & annulation :** un unique pool `baseClient` est partagé (`newBuilder()` léger pour les timeouts configurables), chaque requête utilise `suspendCancellableCoroutine` (annulation immédiate du `Call` OkHttp quand l'utilisateur annule ou quitte l'écran) et la taille de réponse est plafonnée à **4 Mo**.
- **Basculement secours strict (`askWithConnections`) :** le fournisseur de secours (si activé) n'est sollicité **que** sur erreurs temporaires (`408`, `429`, `500`, `502`, `503`, `504`, timeout, coupure réseau). Les erreurs de configuration ou d'authentification (`400`, `401`, `403`, `404`) ne déclenchent **jamais** de bascule silencieuse vers la connexion de secours.
- **Consentement explicite :** un avertissement informe l'utilisateur avant l'envoi d'extraits ou questions vers une API tierce configurée (`aiExternalConsentAccepted`).
- **Preuves automatisées :** tous ces comportements sont vérifiés dans `AiUniversalClientTest` (`5/5`) et `BackupAndSecurityTest` (`5/5`).

## 4. Firebase optionnel & build publique sans secrets

- `app/build.gradle.kts` (`missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN`) et `gradle.properties` (`googleServices.missing.passthrough=true`) permettent de compiler et d'exécuter l'application sans `app/google-services.json` dans le dépôt public GitHub.
- En l'absence de configuration Firebase valide, `AppCheckInit` ignore proprement l'initialisation App Check, toutes les fonctions hors ligne (Coran Hafs/Warsh, Tafsir cache, Podcasts téléchargés, Encyclopédie, Hadiths, Bibliothèque SAF) et toute API OpenAI-compatible restent pleinement opérationnelles.
- Si l'utilisateur sélectionne le profil optionnel `Gemini (Firebase)` sans configuration Firebase dans la build, `IslamicAiAssistant` retourne une `AiProviderException` explicite sans crash.
- **Activation Gemini via Firebase AI Logic :** provisionner Firebase dans AI Studio (ou placer un `app/google-services.json` personnel localement hors Git / secret CI) avec App Check activé ; ne jamais commiter de clés privées ni de jetons de débogage dans le dépôt public.
