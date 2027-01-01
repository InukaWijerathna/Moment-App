# Time Until — Countdown & Count-up App

**An ad-free Android app for the moments ahead and the memories behind.**

Time Until (formerly Moment) tracks upcoming events and time elapsed since past events, with monochrome cards, dot-matrix lettering, and a red accent.

## Why I built this

I wanted a countdown app for my own requirements: track events that have passed and those still to come, in a clean interface, **without ads**. Time Until was built to meet that need. There are no advertising SDKs, subscriptions, accounts, or tracking services. It works offline and does not request internet access.

## Screenshots

| Your timeline | Less than a day away |
| --- | --- |
| <img src="docs/screenshots/home-dark.png" width="280" alt="Timeline in dark mode (previous branding)"> | <img src="docs/screenshots/timer.png" width="280" alt="Large live timer for an event under 24 hours away"> |

## Features

- Live countdowns for upcoming events and elapsed time for past events.
- Automatic emphasis: large day count at 24 hours or more; large `HH:MM:SS` timer and small day count below 24 hours.
- Add, edit, and delete events with native date and time pickers.
- All, Upcoming, and Past filters, plus Life, Travel, and Work categories.
- Light and dark themes, an adaptive hourglass launcher icon, and themed Android icon support.
- Local storage that survives app restarts.
- No ads, account signup, or internet requirement.

## Install

1. Open [Releases](https://github.com/InukaWijerathna/Time-Until-App/releases/latest).
2. Download the latest release APK to your Android phone. The v1.0.2 release lists `TimeUntil-v1.0.2.apk` and `SHA256SUMS.txt`.
3. Open the APK and allow installation from that source if Android asks.

Requires **Android 8.0 (API 26) or later**. This is a directly distributed APK, not a Play Store listing.

## Use

Tap **New Moment**, enter a title, choose the event date, time, and category, then save. Tap an event card to edit it or delete it. Use the filters to explore upcoming and past moments, and the top-right theme control to switch appearance.

The first launch includes three sample events; edit or delete them to make the timeline yours. Event dates use your device's time zone. The timer updates while the app is open.

## Privacy and scope

Events and the theme preference are stored locally with Android SharedPreferences. No analytics or ad SDKs are included, and the manifest declares no network permission. Android's system backup may include app data when enabled on your device. Clearing app data removes locally stored events.

This release does not include notifications, home-screen widgets, recurring events, or cloud sync. Time Until is independently developed.

## Build

Built with Kotlin, Jetpack Compose, and Material 3.

- JDK 17 or 21
- Android SDK Platform 35 and Build Tools 35
- Android Studio, or the included Gradle wrapper

Open the project in Android Studio and let Gradle sync. For command-line builds, set `JAVA_HOME` and configure your Android SDK through `local.properties` or `ANDROID_HOME`.

```powershell
# Windows
.\gradlew.bat assembleDebug
```

```sh
# macOS / Linux
./gradlew assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

### Signed releases

To sign your own build, generate an Android signing keystore and create an untracked `release-signing.properties` at the project root:

```properties
storeFile=C\:/path/to/your-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```

Then run `gradlew.bat assembleRelease` on Windows or `./gradlew assembleRelease` on macOS/Linux. Output: `app/build/outputs/apk/release/app-release.apk`. Without this local configuration, release builds are unsigned. Keep your keystore and credentials private and backed up; app updates must use the same signing key.

## Validation

The app has been built and exercised on an Android emulator. Checks covered live countdowns, event creation and editing, delete confirmation and cancellation, persistence after restart, upcoming/past filters, both themes, and the automatic transition below 24 hours for the timer layout. Physical-device testing is still welcome.

## Copyright and source availability

Copyright © 2027 Inuka Wijerathna. All rights reserved to the original work.

Source code is provided for reference. No open-source license is granted. Third-party components remain subject to their respective licenses.
