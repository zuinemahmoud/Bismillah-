

---

## Mission Globale — Mise à jour & vérifications locales (décembre 2026)

- **Coran (5 espaces inspirés fonctionnellement d'El-Mohafez) :** Lecture (`Surahs/Juz/Favoris/Collections`), Écoute (répétition `1..100/∞` + pause configurable), Hifz guidé (masquage progressif + révélation temporaire + enregistrement vocal privé optionnel `RECORD_AUDIO`), Révision espacée (`J+1 / J+3 / J+7 / J+14 / J+30`, lecture ≠ mémorisation), et Tadabbur / Tajwid (transparence Hafs 604 pages vs Warsh/Qaloun).
- **10 écritures arabes / coraniques locales (`font-util`) :** `Amiri Quran` (Uthmani authentique), `Amiri`, `Harmattan` (style maghrébin clair), `Lateef`, `Scheherazade New`, `Noto Naskh Arabic`, `Mirza`, `Katibeh`, `Aref Ruqaa`, `Reem Kufi` (+ `Plus Jakarta Sans`).
- **14 thèmes harmonisés (contraste WCAG AA ≥ 4.5:1 vérifié) :** Crème Mushaf, Vert Marocain, Olivier, Bleu Andalous, Azur Chefchaouen, Sable du Sahara, Marron Doux, Terre de Marrakech, Sépia Manuscrit, Lavande, Nuit de Médine, Noir Pur AMOLED, Clair Classique, Sombre Classique (+ bouton de retour au thème précédent).
- **الفقيه — Al-Faqih & Gemini API (Primary/Fallback) :** Client REST `GeminiNativeClient` indépendant (en-tête `x-goog-api-key`, HTTPS strict, découverte `/models`, zéro nom de modèle codé en dur, basculement automatique sur erreur transitoire uniquement), dictée vocale sur appui explicite et lecture audio arabe via les voix TTS réellement installées sur l'appareil.
- **Navigation, Widgets & Automations :** Menu flottant personnalisable (RTL), **5 widgets Android** (Prières, Reprise Coran, Tasbih interactif `+1/↺` persisté, Adhkar du moment, Al-Faqih) avec galerie intégrée et épinglage système, Mode calme prière **DND opt-in** (avec restauration sécurisée du profil précédent), tâches automatiques (Adhkar matin/soir, Coran quotidien, révision Hifz, Sourate Al-Kahf vendredi, sommeil), guide interactif en 7 étapes (rejouable depuis les réglages) et catalogue enrichi (50+ villes dont régions du Maroc, 20+ Adhkar vérifiés).
- **Vérifications locales :** `71/71` tests réussis (`13` suites, 0 échec) · APK debug : `app/build/outputs/apk/debug/app-debug.apk` (`30 720 346` octets, SHA-256 `aa54d4352ecf18f28e902137b9e46a03b51f1bbe13b2f144efe854273c73d152`, ZIP intact).
