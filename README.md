# WAVI — Your Entire Digital World (Phase 1 Foundation)

Offline-first, privacy-first Android + Tablet application built with **Kotlin + Jetpack Compose + Clean Architecture + Hilt + Room + EncryptedSharedPreferences**.

## Phase 1 Included
- **Design Identity:** Mehndi Green (`#718B68`), Petal Green (`#C5D7B9`), Cream (`#F7F3E9`), Frosted Glass cards, adaptive Phone & Tablet grid.
- **Privacy-Safe Device Identity:** Auto-generated random UUID (`WaviDeviceIdProvider`), never IMEI or hardware IDs.
- **Authentication & Recovery:**
  - Registration (Profile Name, Unique Username, PBKDF2-HMAC-SHA256 Password, Secret Question + Hashed Answer, One-time Recovery Code).
  - Login with Remember Me, Login History, Logout & Logout All Devices.
  - Forgot Password via Secret Question or Recovery Code.
- **Offline Room Database:** `wavi_offline.db` (`user_profiles`, `login_history`).
- **New Supabase Backend Migration:** `supabase/migrations/001_wavi_foundation.sql` with strict RLS.

## Building the APK
- **Option A (Local):** Open `c:\Users\Win_11\Downloads\wavi-app` in **Android Studio** (with JDK 17 + Android SDK 35) and run **Build → Build APK(s)** or install directly to your tablet via USB Debugging (`adb install`).
- **Option B (Cloud CI):** Push this folder to a GitHub repo; `.github/workflows/android-apk.yml` automatically runs unit tests and builds `wavi-phase1-debug-apk` for download.
