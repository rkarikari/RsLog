# 📡 RsLog — Android App

**Full-featured amateur radio station logger for Android**  
Version 1.001 · Built with Jetpack Compose · Room · Hilt · Firebase · ADIF 3.1.4

---

## ✨ Features

| Feature | Description |
|---|---|
| **QSO Logger** | Full-form entry: callsign, date, time UTC, band, mode, frequency, RST, name, QTH, DXCC, grid, power, notes |
| **Logbook** | Searchable, filterable table with band/mode filters and quick edit/delete |
| **Stats** | Band/mode/continent/DXCC breakdowns with progress bars and award tracking |
| **LoTW** | Full Logbook of The World support — ADIF export, bulk marking, confirmation import |
| **QSL Manager** | Per-QSO QSL status (Sent/Confirmed) with email integration |
| **ADIF Import/Export** | ADIF 3.1.4 full spec; import from file or paste; CSV export |
| **Cloud Sync** | Firebase Firestore push/pull with smart merge (newest-wins per QSO) |
| **Multi-operator** | Admin + operator roles; admin approves registrations; separate QSO logs per callsign |
| **Callsign Lookup** | HamQTH (free) + QRZ XML API with auto-fill of DXCC, CQ/ITU zone, continent, grid |
| **DXCC Data** | Built-in 340+ entity prefix database for instant offline DXCC/zone/continent lookup |
| **Offline-first** | Room SQLite database — full functionality without internet |
| **Dark Theme** | Deep navy dark UI matching the original web app design |
| **Splash Screen** | Native Android 12+ SplashScreen API with branded icon |

---

## 🏗 Tech Stack

```
UI            Jetpack Compose + Material 3
Navigation    Navigation Compose
Database      Room 2.6 (SQLite, per-device)
DI            Hilt 2.54
Prefs         DataStore Preferences (session, settings)
Cloud         Firebase Firestore
Auth          Firebase Auth (optional) + Google Sign-In
Network       OkHttp 4 (callsign lookup, DX cluster)
Background    WorkManager (auto-sync)
Build         AGP 8.7 · Kotlin 2.0 · KSP 2.0
Min SDK       26 (Android 8.0 Oreo)
Target SDK    35 (Android 15)
```

---

## 🚀 Quick Start

### 1. Open in Android Studio Ladybug / Hedgehog (Panda)

```
File → Open → select RsLog/   (the unzipped folder)
```

### 2. Sync Gradle

Android Studio will prompt you to sync. Click **Sync Now**.

### 3. Build & Run

```
Run → Run 'app'   (or Shift+F10)
```

The app works fully **without Firebase** — cloud sync will show a setup banner.

---

## ☁ Cloud Sync Setup (Optional)

1. Create a project at [console.firebase.google.com](https://console.firebase.google.com)
2. Add an Android app with package `com.radiosport.hamlog`
3. Enable **Firestore Database** (start in test mode)
4. Download `google-services.json` → place it in `app/`
5. Rebuild the app

### Firestore Security Rules (recommended)
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /logs/{callsign}/qsos/{qsoId} {
      allow read, write: if request.auth != null
        && request.auth.token.callsign == callsign;
    }
  }
}
```

---

## 🔧 Module Structure

```
app/src/main/java/com/radiosport/hamlog/
├── data/
│   ├── db/
│   │   ├── dao/          QsoDao, UserDao
│   │   ├── entity/       QsoEntity, UserEntity (+ mappers)
│   │   └── AppDatabase.kt
│   ├── model/            Qso, User, StationSettings, DxSpot, CallsignInfo
│   ├── prefs/            PrefsManager (DataStore)
│   └── repository/       QsoRepository, AuthRepository
├── ui/
│   ├── auth/             AuthScreen (Login, Register, Setup)
│   ├── log/              LogScreen (QSO form + recent contacts)
│   ├── logbook/          LogbookScreen (searchable full log)
│   ├── stats/            StatsScreen (charts, awards)
│   ├── lotw/             LotwScreen (LoTW workflow)
│   ├── qsl/              QslScreen (QSL manager)
│   ├── adif/             AdifScreen (import/export)
│   ├── sync/             SyncScreen (Firebase)
│   ├── settings/         SettingsScreen
│   ├── admin/            AdminScreen (user management)
│   ├── components/       Shared Compose components
│   ├── navigation/       NavGraph, Routes
│   └── theme/            Color, Theme (M3 dark)
├── util/
│   ├── AdifUtil.kt       ADIF 3.1.4 import/export, CSV export
│   ├── CallsignLookup.kt HamQTH + QRZ XML lookup
│   └── DxccData.kt       340+ DXCC entities, WAS states
├── viewmodel/
│   ├── AuthViewModel.kt
│   ├── LogViewModel.kt
│   ├── SettingsViewModel.kt
│   └── SyncViewModel.kt
├── AppModule.kt          Hilt DI module
├── HamLogApp.kt          Application class
└── MainActivity.kt
```

---

## 🔐 Authentication Flow

```
First launch → Setup Admin → Login
              ↓
         Admin creates operator accounts  OR  operators self-register
              ↓
         Admin approves pending registrations in Admin Panel
              ↓
         Operators log in and access their own QSO log
```

Password hashing: **SHA-256( callsign:password )** — identical to the original web app,  
so passwords carry over from the HTML version if you migrate the user database.

---

## 📤 ADIF Export Fields

All required LoTW fields are included:

```
CALL, QSO_DATE, TIME_ON, BAND, MODE, FREQ, RST_SENT, RST_RCVD,
STATION_CALLSIGN, MY_GRIDSQUARE, MY_CQ_ZONE, MY_ITU_ZONE,
NAME, QTH, DXCC, CQZ, ITUZ, CONT, GRIDSQUARE, TX_PWR, COMMENT,
QSL_SENT, QSL_RCVD, APP_LOTW_QSO_UPLOAD_STATUS, APP_LOTW_QSO_VERIFY_STATUS
```

---

## 📦 Building a Release APK

```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

For a signed bundle (Play Store):
```bash
./gradlew bundleRelease
```

---

## 🛠 Extending the App

| Want to add… | Where to look |
|---|---|
| New fields on QSO form | `Qso.kt`, `QsoEntity.kt`, `LogViewModel.kt`, `LogScreen.kt` |
| New band or mode | `Qso.BANDS` / `Qso.MODES` lists in `Qso.kt` |
| DX Cluster live feed | `DxClusterClient.kt` + new `DxClusterScreen` |
| Contest logging | Add contest fields to `Qso`, new `ContestScreen` |
| CAT radio control | Add a new `CatControlModule` + Hamlib wrapper |
| Beacon / WSPR decode | New screen + WebSocket feed |
| QRZ photo display | `coil-compose` already included — add `AsyncImage` |

---

## 👤 Original Author

**9G5AR · R.N.K 9G5AR RadioSport**  
Original web app → converted to native Android

---

## 📄 License

MIT — free to use, modify, and distribute.  
Attribution appreciated but not required.
