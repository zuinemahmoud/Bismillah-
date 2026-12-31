# Google Play Store Readiness & Submission Guide

**App Name:** `Bismillah` (9 characters, <= 30 char Play limit)  
**Package ID:** `com.aistudio.rafiqislam.kqmwzp`  
**Target / Compile SDK:** `37` | **Min SDK:** `24`  
**Monetization / Ads:** `No ads` (zero Ad SDKs, zero advertising trackers)

---

## 1. Store Listing Copy (Ready to Paste)

### English (`en-US` — Default)
- **App Name (<=30):** `Bismillah`
- **Short Description (<=80):** `Offline Quran (Hafs & Warsh), Prayer Times, Qibla, Hijri Calendar, Adhkar & Fiqh` (79 chars)

### Français (`fr-FR`)
- **App Name (<=30):** `Bismillah`
- **Short Description (<=80):** `Coran hors ligne (Hafs & Warsh), Prières, Qibla, Hijri, Adhkar & Apprentissage` (79 chars)

### العربية (`ar`)
- **App Name (<=30):** `بِسْمِ اللَّهِ` (or `Bismillah`)
- **Short Description (<=80):** `القرآن الكريم دون إنترنت وأوقات الصلاة والقبلة والتقويم الهجري والأذكار والتعلّم`

### Español (`es-ES`)
- **App Name (<=30):** `Bismillah`
- **Short Description (<=80):** `Corán sin conexión (Hafs y Warsh), Oraciones, Qibla, Hiyri, Adhkar y Aprendizaje`

---

## 2. Data Safety Form (Play Console)

- **Does your app collect or share any of the required user data types?**  
  - Quran text, prayer timetables, Hijri calendar, Dhikr counters, bookmarks, notes, and learning progress stay locally on-device (Room / DataStore).
  - If the user opts in to **Al-Faqih AI** or connects their own API endpoint, the user's question is transmitted over HTTPS solely to fulfill that request (disclosed and gated by explicit in-app consent).
  - Custom API keys are encrypted on-device with Android Keystore (`AES-256/GCM`) and excluded from Android cloud backups (`backup_rules.xml` & `data_extraction_rules.xml`).
  - **No data is sold to third parties. Zero advertising IDs or telemetry trackers are used.**

---

## 3. Permissions & App Access Declarations

| Permission | Justification in Play Console | User Control |
| :--- | :--- | :--- |
| `SCHEDULE_EXACT_ALARM` | **Alarms & reminders**: punctual Fajr wake-up and daily Adhan prayer alerts. App degrades gracefully to `setAndAllowWhileIdle` if denied. | Optional toggle + system settings deep-link |
| `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` | Optional GPS lookup for local prayer time calculation and Qibla compass calibration. | Optional runtime prompt; manual city selector works offline |
| `RECORD_AUDIO` | Optional microphone input for Tajwid recitation practice and Al-Faqih voice dictation. | Optional runtime prompt only on user tap |
| `POST_NOTIFICATIONS` | Adhan notifications, Hijri event reminders, audio controls, and live prayer countdown. | Optional runtime prompt (Android 13+) |
| `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Continuous background Quran recitation & radio playback (`QuranAudioService`) with notification controls. | Active only while playing audio |
| `ACCESS_NOTIFICATION_POLICY` | Optional Prayer Quiet Mode during prayer windows (off by default). | Requires explicit user system DND grant |

---

## 4. Generating the Permanent Play Upload Keystore (`.aab`)

Play Console requires builds signed consistently with your upload key (`alias = upload`, matching `app/build.gradle.kts` `signingConfigs.release`):

```bash
keytool -genkeypair -v -keystore my-upload-key.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

For GitHub Actions automated signed `.aab` & `.apk` releases (`/.github/workflows/build-apk.yml`), add these Repository Secrets:
1. `RELEASE_KEYSTORE_BASE64`: `base64 -w 0 my-upload-key.jks`
2. `RELEASE_STORE_PASSWORD`: your keystore password
3. `RELEASE_KEY_PASSWORD`: your key password

Build locally with Gradle:
```bash
KEYSTORE_PATH=/path/to/my-upload-key.jks STORE_PASSWORD=... KEY_PASSWORD=... \
  ./gradlew :app:bundleRelease
```
Output bundle: `app/build/outputs/bundle/release/app-release.aab` (also upload `app/build/outputs/mapping/release/mapping.txt` to Play Console for deobfuscated crash reports).
