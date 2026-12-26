<div align="center">

<br />

# IRONLOG

### Native Android Strength Training & Workout Tracker

Built with **Kotlin**, **Jetpack Compose**, and **Material Design 3** — engineered for fast gym-floor logging, unlimited routines, deep strength analytics, and offline-first reliability with optional Firebase cloud sync.

<br />

[![GitHub Release](https://img.shields.io/github/v/release/KedarPaul320/IronLog?style=for-the-badge&color=1A84FF&label=Download%20APK)](https://github.com/KedarPaul320/IronLog/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-1A84FF?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=for-the-badge&logo=android&logoColor=black)](https://developer.android.com/)
[![Room](https://img.shields.io/badge/Room-Offline--First-0B0E14?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![Firebase](https://img.shields.io/badge/Firebase-Firestore%20%26%20Auth-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/)

<br />

</div>

---

## Overview

**IronLog** is a precision strength-training companion modeled after modern dark-mode workout loggers. Every advanced training tool—unlimited routines, a pre-built 6-day Push/Pull/Legs program, barbell plate loading, warm-up calculators, anatomical exercise illustrations, 1RM analytics, and muscle-group heatmaps—is built natively into the app with zero paywalls.

It runs **100% offline-first** via local Room persistence and seamlessly upgrades to **real-time multi-device cloud sync** when signed in with Google via Jetpack Credential Manager and Cloud Firestore.

---

## Core Features

| Area | Highlights |
| :--- | :--- |
| **Active Workout Logger** | Live session duration, total volume, and set counter; per-set **Warm-Up (`W`)**, **Normal (`1, 2, 3`)**, **Failure (`F`)**, and **Drop (`D`)** tags; previous-session auto-fill; **Reps / Rep-Range** toggle; superset linking; instant PR detection; and a minimized floating workout bar across tabs. |
| **Gym-Floor Tools** | Visual **Barbell Plate Calculator** (custom bar weights + color-coded plate breakdown per side), **Warm-Up Set Calculator**, **RPE Reference Guide**, and an integrated **Rest Timer** with `+15s / -15s` adjustments and haptic feedback. |
| **Exercise Library & Art** | **100+ built-in exercises** filterable by muscle group and equipment, custom exercise creation, and live anatomical illustrations powered by **Open-Exercise-Art** with custom Jetpack Compose Canvas fallbacks highlighting target muscles in coral-red. |
| **Unlimited Routines** | Zero routine limits, custom folder organization, drag-free routine editor, routine detail previews, and a pre-seeded **6-Day Push / Pull / Legs** split ready to lift on day one. |
| **Statistics & Muscle Heatmap** | Estimated **1RM (Epley)** progression charts, weekly volume and set-count trends, training streak calendar, **Body Muscle Heatmap**, personal record trophy tracking, and body-measurement logs. |
| **Guided Onboarding Flow** | Multi-slide login carousel with real Google Sign-In (`CredentialManager`), followed by a streamlined onboarding flow featuring username checks, unit preferences (`kg`/`lbs`, `cm`/`in`), interactive wheel pickers (birthday & height), and a smooth sliding bodyweight ruler. |
| **Adaptive Material 3 UI** | True OLED dark theme (`#000000` / `#1C1C1E` surfaces with `#1A84FF` accent), edge-to-edge insets, responsive `NavigationBar` on phones and `NavigationRail` on tablets/foldables. |

---

## Architecture

IronLog follows **MVVM** with unidirectional state flow (`StateFlow` + `collectAsStateWithLifecycle`) and a clean **offline-first repository abstraction** (`IronLogDataSource`):

```
UI Layer (Jetpack Compose Screens & Reusable Components)
       │
       ▼
ViewModel Layer (IronLogViewModel + AnalyticsEngine)
       │
       ▼
Data Layer (IronLogDataSource)
  ├── Local:  Room Database (IronLogRoomDatabase) + DataStore Preferences
  └── Cloud:  Firebase Firestore (IronLogRepository) + Credential Manager Auth
```

### Project Structure

```text
.
├── .github/
│   └── workflows/
│       └── release.yml                      # Automated APK build & GitHub Release workflow
├── app/
│   ├── build.gradle.kts                     # Module build config & dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt          # Adaptive shell, DataStore & auth/onboarding gate
│       │   │   ├── data/
│       │   │   │   ├── catalog/
│       │   │   │   │   ├── ExerciseCatalog.kt        # 100+ exercises & 6-day PPL templates
│       │   │   │   │   └── ExerciseArtRegistry.kt    # Open-Exercise-Art remote illustration loader
│       │   │   │   ├── firebase/
│       │   │   │   │   ├── AuthHelper.kt             # Google Sign-In via Credential Manager
│       │   │   │   │   └── FirestoreErrorHandler.kt  # Structured Firestore error handling
│       │   │   │   ├── local/
│       │   │   │   │   └── IronLogRoomDatabase.kt    # Offline-first Room entities & DAOs
│       │   │   │   ├── model/
│       │   │   │   │   └── Models.kt                 # Domain & UI models
│       │   │   │   └── repository/
│       │   │   │       ├── IronLogDataSource.kt      # Unified repository contract
│       │   │   │       └── IronLogRepository.kt      # Firestore real-time cloud repository
│       │   │   ├── domain/
│       │   │   │   └── AnalyticsEngine.kt            # 1RM, PR detection, volume & heatmap logic
│       │   │   ├── viewmodel/
│       │   │   │   └── IronLogViewModel.kt           # App state, active session & rest timer
│       │   │   └── ui/
│       │   │       ├── components/
│       │   │       │   ├── HevyComponents.kt         # Shared cards, avatars & sheets
│       │   │       │   ├── HevyExerciseArt.kt        # 31 anatomical Canvas exercise illustrations
│       │   │       │   ├── HevyIcons.kt              # Custom vector icons
│       │   │       │   └── WorkoutToolsDialogs.kt    # Plate calculator, warm-up & RPE dialogs
│       │   │       ├── screens/
│       │   │       │   ├── AuthScreen.kt             # Carousel welcome & login screens
│       │   │       │   ├── OnboardingWizardScreen.kt # Guided profile & unit setup flow
│       │   │       │   ├── OnboardingPickers.kt      # Wheel pickers & sliding weight ruler
│       │   │       │   ├── OnboardingExtraSteps.kt   # Goals, experience & welcome tour
│       │   │       │   ├── HomeScreen.kt             # Workout feed & quick stats
│       │   │       │   ├── WorkoutTabScreen.kt       # Routines, folders & quick start
│       │   │       │   ├── RoutineDetailScreen.kt    # Routine preview & muscle breakdown
│       │   │       │   ├── RoutineEditorScreen.kt    # Create & edit custom routines
│       │   │       │   ├── ActiveWorkoutScreen.kt    # Live gym-floor workout logger
│       │   │       │   ├── ExploreScreen.kt          # Curated programs & splits
│       │   │       │   ├── ExerciseLibraryScreen.kt  # Searchable exercise directory
│       │   │       │   ├── ProfileAnalyticsScreen.kt # Profile, calendar & progress charts
│       │   │       │   ├── StatisticsHubScreen.kt    # Muscle heatmap, 1RM & reports
│       │   │       │   └── HevySettingsScreen.kt     # Units, preferences & account sync
│       │   │       └── theme/
│       │   │           ├── Color.kt                  # Palette tokens
│       │   │           ├── Theme.kt                  # Material 3 dark/light themes
│       │   │           └── Type.kt                   # Typography scale
│       │   └── res/                                  # Adaptive icon, drawables, fonts & strings
│       └── test/java/com/example/                    # Unit & Robolectric tests
├── gradle/
│   └── libs.versions.toml                            # Centralized Gradle Version Catalog
├── firestore.rules                                   # Zero-trust Firestore security rules
├── firestore.test.js                                 # Firestore rules emulator tests
├── firebase.json                                     # Firebase emulator & rules config
└── .env.example                                      # Environment variable template
```

---

## Tech Stack

| Category | Libraries & Tools |
| :--- | :--- |
| **Language & UI** | Kotlin `2.4`, Jetpack Compose (BOM `2026.06.01`), Material Design 3, Material Icons Extended |
| **Architecture** | MVVM, Kotlin Coroutines & Flow, Lifecycle `collectAsStateWithLifecycle`, Kotlinx Serialization |
| **Local Storage** | Room `2.7.0` (KSP `2.3.14`), Jetpack DataStore Preferences `1.1.7` |
| **Cloud & Auth** | Firebase BOM `35.1.0` (Auth + Cloud Firestore), Jetpack Credential Manager `1.5.0`, Google Identity `1.1.1` |
| **Media & Imagery** | Coil Compose `2.7.0`, Custom Jetpack Compose Canvas Graphics |
| **Testing** | JUnit 4, Robolectric `4.16.1`, Compose UI Test |
| **SDK Targets** | `minSdk 24` · `targetSdk 37` · `compileSdk 37` · Java `11` |

---

## Getting Started

### Prerequisites

- **Android Studio** (Meerkat / Narwhal or newer) with JDK 17+
- **Android SDK 37** installed via SDK Manager

### 1. Clone & Open

```bash
git clone https://github.com/KedarPaul320/IronLog.git
cd IronLog
```

Open the project in Android Studio and let Gradle sync via `gradle/libs.versions.toml`.

---

## Releasing via GitHub Releases

IronLog includes an automated GitHub Actions workflow (`.github/workflows/release.yml`) that builds an installable Android `.apk` + SHA-256 checksum and publishes it directly to **GitHub Releases**.

### Option A — 1-Click Release from GitHub (No Terminal Required)

1. Open the **Actions** tab in [`KedarPaul320/IronLog`](https://github.com/KedarPaul320/IronLog/actions).
2. Select **Build & Release Android APK** → click **Run workflow**.
3. Enter a version tag (e.g. `v1.0.0`) and optional release notes, then click **Run workflow**.
4. Once finished (~3 minutes), share `https://github.com/KedarPaul320/IronLog/releases/latest` with your friends so they can download and install the APK directly on Android.

### Option B — Tag-Triggered Release

```bash
git tag v1.0.0
git push origin v1.0.0
```

### Optional GitHub Secrets (for Signed Production APKs & Cloud Sync)

The workflow works immediately with **zero secrets** (building an offline-first installable APK). To enable permanent release signing (so friends can update in place without reinstalling) and Firebase cloud sync, add these under **Settings → Secrets and variables → Actions**:

| Secret Name | Purpose |
| :--- | :--- |
| `GOOGLE_SERVICES_JSON_BASE64` | Base64-encoded `app/google-services.json` (required for Google Sign-In & Firebase) |
| `FIRESTORE_DATABASE_ID` | Named Firestore database ID from `firebase_applet_config.xml` |
| `DEBUG_KEYSTORE_BASE64` | *(Quickest)* Base64-encoded registered `debug.keystore` matching your Firebase SHA-1 |
| `KEYSTORE_BASE64` | *(Production)* Base64-encoded release `.jks` keystore (`keyAlias = "upload"`) |
| `STORE_PASSWORD` | Release keystore password (paired with `KEYSTORE_BASE64`) |
| `KEY_PASSWORD` | Upload key password (paired with `KEYSTORE_BASE64`) |

### 2. Optional: Enable Firebase Cloud Sync

IronLog works out of the box with local Room persistence. To enable Google Sign-In and multi-device Firestore sync:

1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/) and enable **Cloud Firestore** and **Authentication → Google**.
2. Register an Android app using your package name (`applicationId` in `app/build.gradle.kts`) and your debug/release SHA-1 & SHA-256 fingerprints.
3. Download `google-services.json` and place it in `app/google-services.json` *(excluded from Git via `.gitignore`)*.
4. Deploy the included zero-trust security rules:

```bash
firebase deploy --only firestore:rules
```

### 3. Build & Run Tests

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run local JVM & Robolectric tests
./gradlew :app:testDebugUnitTest
```

---

## Security & Git Hygiene

- **No committed secrets:** `.gitignore` automatically excludes `local.properties`, `.env`, `*.keystore`, `*.jks`, `debug.keystore.base64`, `app/google-services.json`, and `firebase_applet_config.xml`.
- **Zero-trust Firestore rules:** `firestore.rules` restricts every document strictly to its authenticated owner (`request.auth.uid == userId`) with field validation and no anonymous access.

---

## Credits

- **Exercise Illustrations:** Live open-source exercise diagrams are loaded from [AlexMollard/Open-Exercise-Art](https://github.com/AlexMollard/Open-Exercise-Art) (licensed under **CC BY-SA 4.0**), paired with custom native Compose Canvas anatomical fallbacks for offline use.

---

<div align="center">
  <sub>Built with Jetpack Compose & Material 3 · Lift heavy, track cleanly.</sub>
</div>
