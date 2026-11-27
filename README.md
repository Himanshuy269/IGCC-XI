# 🏏 IGCC XI — Cricket Live Scoring & Analytics App

[![Version](https://img.shields.io/badge/version-1.3.10-blue.svg)](https://github.com/Himanshuy269/IGCC-XI/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-purple.svg)](https://kotlinlang.org)
[![Android](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024%2B)-green.svg)](https://developer.android.com)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-brightgreen.svg)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Database-Firebase%20Firestore-orange.svg)](https://firebase.google.com)

A modern, fast, and production-ready Android cricket scoring app tailored for cricket clubs, tournaments, and gully cricket matches. Built from scratch with **Kotlin**, **Jetpack Compose**, **Material 3**, **Clean Architecture**, and **Firebase Firestore** for real-time cloud sync.

---

## ✨ Features

### 🎨 Modern Adaptive UI & Navigation
- **Responsive Layout**: Automatically adapts between a **mobile bottom navigation bar** and a **tablet/desktop left workspace sidebar** (`Home`, `Scorecards`, `Rankings`, `+ Create match`, `Active scorers`, `Help & support`) for wide screens (`>= 768dp`).
- **Unified Design System**: Soft mint-to-lavender gradient canvas, crisp white cards with subtle borders, deep forest green (`#126442`) accents, and full **edge-to-edge** system bar inset handling.
- **Quick Header Actions**: Direct access to **Update app** and the **Player profile** directory from every top-level screen.

### 🏠 Home Dashboard
- **Time-Aware Greeting & Quick Actions**: Dynamic morning/afternoon/evening greeting with `+ Create match` and live `Active scorers` presence pill.
- **Season Summary Cards**: At-a-glance counts for **Total matches**, **Live ongoing** (with `LIVE` badge), **Completed**, and **Upcoming** matches.
- **On the Pitch**: Live match cards with real-time scores, target equations, `CRR` / `RRR`, live striker & bowler pills, and one-tap **Live scorecard** access.
- **Recent Results**: Clean match result table on wide screens and compact result cards on mobile.

### 📖 The Scorebook (Scorecards)
- **Smart Search & Date Filters**: Search by team or match, filter by **All dates**, **Today**, **Tomorrow**, or pick any date via **Calendar**.
- **Status Segmented Tabs**: Filter across **All**, **Live**, **Completed**, and **Upcoming** matches with live counters.
- **Card Actions**: Open live scoring or full match details, export **PDF scorecards**, or delete matches created by you.

### 🏆 The Game Changers (Rankings & Leaderboards)
- **Batting & Bowling Toggle Row**: Switch cleanly between **Batting Ranking** and **Bowling Ranking** with animated transitions.
- **Leader Highlight Cards**: Dedicated **Batting Leader** and **Bowling Leader** cards with player avatars and key season stats.
- **Detailed Stats & Sorting**:
  - **Batsmen**: `RUNS`, **4s**, **6s**, `AVG`, `SR`, innings, and highest score — sortable by **Runs**, **Sixes (6s)**, **Strike Rate**, or **Highest**.
  - **Bowlers**: `WKTS`, **Maiden Overs (`MDN`)**, `ECON`, `AVG`, overs, and best figures — sortable by **Wickets**, **Economy**, or **Maidens**.
- **Player Profiles & Avatars**: Tap any player to customize their profile photo or avatar preset, with unified duplicate-player matching.

### ⚡ Live Scoring & Gully Cricket Rules
- **Live Ball-by-Ball Scoring**: Record runs (0–6), wickets, and extras (wides, no-balls with MCC Free-Hit rule, byes, leg-byes) with undo support and live commentary ticker.
- **Gully Cricket Friendly**:
  - **Custom Team Sizes**: Play with any number of players per side (e.g., 5, 7, 11).
  - **Last Man Standing**: In an $X$-player team, all $X$ wickets must fall; lone batters can continue batting.
  - **Common Player Slot (Odd Total)**: Configure a common player who bats and bowls for both teams, marked with a **CMN** badge.
  - **Boundary Paar Rule**: Dedicated dismissal mode for balls hit directly outside playing grounds.
- **👥 Active Scorers Presence**: Live counter displaying active users connected via Firestore presence.
- **📄 PDF Scorecard Export**: Export and share full match scorecard PDFs (batting, bowling, fall of wickets, overs breakdown).
- **📲 Direct In-App Updates**: Seamless update checks against GitHub Releases with background APK download and installation.

---

## 🛠️ Architecture & Tech Stack

For an in-depth breakdown of the design patterns, Kotlin Coroutines, reactive data pipelines, and junior developer engineering guide, see [ARCHITECTURE.md](ARCHITECTURE.md).

- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 design system
- **Architecture**: Clean Architecture (Domain, Data, UI / Presentation) + MVVM pattern
- **Concurrency & Reactivity**: Kotlin Coroutines, `Flow`, and `StateFlow` with off-thread `flowOn(Dispatchers.Default)`
- **Cloud Backend**: Google Cloud Firestore (real-time listeners and offline caching)
- **Navigation**: Jetpack Navigation Compose with animated transitions and adaptive sidebar/bottom bar shell
- **Testing**: Unit test suite covering scoring engine, rankings, player similarity, and use cases
- **CI/CD**: GitHub Actions automated release pipeline for signed APK artifacts

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug / Meerkat or later
- JDK 17 or 21 (bundled JBR recommended)
- Android SDK 35+ (minSdk 24)

### Clone & Build
```bash
# Clone the repository
git clone https://github.com/Himanshuy269/IGCC-XI.git
cd IGCC-XI

# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

---

## 📦 Downloads

Grab the latest signed APK directly from the [GitHub Releases](https://github.com/Himanshuy269/IGCC-XI/releases) page.

---

## 📄 License
This project is maintained for the IGCC cricket club.
