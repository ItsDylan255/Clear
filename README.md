# Clear

**A calm, private companion for your mental well-being on Android.**

[![Latest release](https://img.shields.io/github/v/release/ItsDylan255/Clear?label=release)](https://github.com/ItsDylan255/Clear/releases/latest)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3ddc84)
![Languages](https://img.shields.io/badge/languages-English%20%7C%20German-8fb5dd)

Clear helps you notice how you are doing, find support in difficult moments and collect the things that keep you grounded. Everything stays on your phone: no accounts, no cloud, no tracking and no internet connection needed.

<p align="center">
  <img src="docs/screenshots/home.png" width="200" alt="Home screen">
  <img src="docs/screenshots/areas.png" width="200" alt="Eight areas with their recent average">
  <img src="docs/screenshots/history.png" width="200" alt="History chart of one area">
  <img src="docs/screenshots/acute.png" width="200" alt="Acute help by emotion">
</p>

> [!IMPORTANT]
> **Clear is not a medical device and does not replace professional help.** It does not diagnose anything. If you are in crisis, please contact your local emergency number or a crisis line right away.

---

## Contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Privacy](#privacy)
- [Installation](#installation)
- [Building from source](#building-from-source)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Status](#status)

## Features

### Check in
- Check-in in three parts: eight areas (mood, joy, energy, clarity, thoughts, connection, calm and satisfaction), a quick fact part (sleep, alcohol, movement, routine, contact, rest, day and your own extras) and successes and good things
- History and charts for every area, over 7 days, 30 days, 90 days or a year
- Validated questionnaires, available every 14 days: **PHQ-9**, **WHO-5** and **WSAS**
- Weekly review on Sundays, "then and now" and connections between the fact part and your areas
- **Personal early warning:** Clear compares the last two weeks to *your own* usual level, not to fixed thresholds, and gently points out when your values have dropped.

### Acute help
- Short, clear exercises for difficult moments, chosen by emotion: anxiety, panic, anger, rumination, sadness, overwhelm, insomnia, loneliness or a general option
- Thought records inspired by cognitive behavioral therapy (CBT)
- An emergency card with your contact person, your plan and your warning signs

### Meditate
- Ten guided meditations with a built-in player (spoken in German)

### My Anchor
- Your personal collection of things that help: quotes, images, music and letters to yourself
- An evening archive of small successes and good moments
- Optional, gentle reminders at fixed or random times

### Settings
- Appearance (light, dark or system) and language (English or German)
- Reminders and your own extras for the check-in
- **Delete everything:** removes all data, files, reminders and settings for good

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/check-in.png" width="200" alt="Check-in question"><br><sub>Check-in</sub></td>
    <td align="center"><img src="docs/screenshots/exercise.png" width="200" alt="An acute help exercise"><br><sub>Acute exercise</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/meditate.png" width="200" alt="Guided meditations"><br><sub>Meditate</sub></td>
    <td align="center"><img src="docs/screenshots/anchor.png" width="200" alt="My Anchor collection"><br><sub>My Anchor</sub></td>
    <td align="center"><img src="docs/screenshots/language.png" width="200" alt="Language setting"><br><sub>Language</sub></td>
  </tr>
</table>

## Privacy

- All data is stored locally in an on-device database.
- No accounts, no analytics, no ads and no network access.
- Android cloud backup and device-to-device transfer are turned off.

## Installation

1. Open the [latest release](https://github.com/ItsDylan255/Clear/releases/latest) on your phone and download `Clear-v<version>.apk`.
2. Open the file and allow your browser to install apps when Android asks.
3. Tap **Install** (or **Update**; your data stays).

Requires **Android 8.0 (API 26)** or newer.

## Building from source

Requirements: Android Studio (or the Android SDK) and JDK 17 or newer.

```bash
git clone https://github.com/ItsDylan255/Clear.git
cd Clear
./gradlew assembleDebug
```

The APK ends up in `app/build/outputs/apk/debug/app-debug.apk`.

Unit tests run with `./gradlew testDebugUnitTest`.

## Tech stack

- Kotlin and Jetpack Compose (Material 3)
- Navigation Compose, ViewModel and StateFlow
- Room as the local database, with its schema exported to `app/schemas/`
- WorkManager for reminders
- Media3 / ExoPlayer for meditations and background music
- Coil for images

## Project structure

```
app/src/main/java/com/example/clear/
├── AppLanguage.kt  App language and the tr("Deutsch", "English") helper
├── data/           Room entities, DAOs, repositories, migrations
├── domain/         Pure logic: levels, weekly review, connections, early warning
├── model/          Static content: areas, exercises, questionnaires, meditations
├── navigation/     Routes and the app's navigation graph
├── playback/       Meditation and music playback
├── reminder/       Reminders and notifications
└── ui/             Compose screens for each area, shared components and theme

```

Every text lives in the code in both languages, for example `tr("Beenden", "End")`. `AppLanguage` decides which one is shown, so a new text is translated right where it is written.

## Status

Clear is an early version (1.3.0). Feedback and ideas are welcome in the [issues](https://github.com/ItsDylan255/Clear/issues).

The screenshots show sample data.
