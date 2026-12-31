# Khidmah for Android

A small native Android app for [khidmah.com.bd](https://khidmah.com.bd/), an online grocery shop for Bangladesh. The app shows the live website, so all products, prices and pages come from there. It has no backend, database or login of its own.

## Status

Version 1.0.0, not yet released. The debug build has been tested on an itel A6611L with Android 15. The website is currently a preview with sample products, and the app shows the same content.

## Features

- Khidmah pages open inside the app, and other websites open in the browser
- Phone and email links open the phone's own apps
- Loading bar and pull-to-refresh
- Android back button moves through page history
- Offline screen with Retry, and automatic reload when the connection returns
- Khidmah icon and splash screen

## Technology

| Item | Version |
|---|---|
| Language | Kotlin, with Android Views and the system WebView |
| Android | 8.0 (API 26) or later; targets Android 16 (API 36) |
| Android Gradle Plugin | 9.5.3 |
| Gradle | 9.6.0, through the included wrapper |
| JDK | 17 |

The app uses three AndroidX libraries: `activity`, `core-splashscreen` and `swiperefreshlayout`. Versions are pinned in [gradle/libs.versions.toml](gradle/libs.versions.toml).

## Getting started

You need:

- JDK 17
- Android SDK with Platform 36, Build Tools 36.0.0 and Platform Tools

Android Studio is optional; everything below runs from a terminal.

1. Tell Gradle where the JDK is, using your own path:

   ```bash
   export JAVA_HOME=/path/to/jdk-17
   ```

2. Create a file named `local.properties` in the project folder with the path to your Android SDK:

   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```

3. Build the debug app:

   ```bash
   ./gradlew assembleDebug
   ```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install on a phone

1. Turn on **USB debugging** in the phone's Developer options and connect it by USB.
2. Run `./gradlew installDebug`.
3. Find Khidmah in the app drawer. To add it to the home screen, press and hold the icon and drag it there.

If Linux reports `no permissions` for the phone, it needs a udev rule. See [Run apps on a hardware device](https://developer.android.com/studio/run/device).

## Tests and code checks

```bash
./gradlew testDebugUnitTest   # link rules
./gradlew lintDebug           # Android lint
```

Lint reports three expected notices about newer versions, because versions are pinned on purpose. Anything else should be fixed.

The unit tests cover only the link rules. Check loading, the back button, pull-to-refresh, the offline screen and rotation on a real phone.

## Release build

```bash
./gradlew assembleRelease   # APK
./gradlew bundleRelease     # App Bundle for Google Play
```

Release signing is not set up yet, so these files are unsigned and cannot be installed. Never commit keystores or passwords.

## Project structure

| Path | Contents |
|---|---|
| `app/src/main/java/bd/com/khidmah/android/MainActivity.kt` | The app's one screen: page loading, errors, back button and links |
| `app/src/main/java/bd/com/khidmah/android/SiteWebView.kt` | WebView with safe settings and pull-to-refresh rules |
| `app/src/main/java/bd/com/khidmah/android/LinkPolicy.kt` | Decides where each link opens |
| `app/src/main/res/` | Layout, text, colours, icon and splash images |
| `app/src/test/` | Unit tests |
| `CLAUDE.md` | Project rules, scope, phases and open decisions |

## Security

- Only `khidmah.com.bd` and `www.khidmah.com.bd` links open inside the app. Unknown link types are blocked.
- Pages with an invalid HTTPS certificate are refused, and unencrypted traffic is not allowed.
- The app asks only for internet access and network status.

## Contributing

Read [CLAUDE.md](CLAUDE.md) first. Keep the app small: a new library or feature needs the owner's approval. Run the tests and lint before each change is merged.

## Licence

This is a private project. The Khidmah name and logo belong to their owner.
