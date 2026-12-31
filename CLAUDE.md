# Khidmah Android app

## 1. Objective

A simple, stable native Android app that shows the existing website https://khidmah.com.bd/ in a WebView. The website is the source of all content.

Use the fewest dependencies and the simplest reliable implementation. Work quickly, but do not skip tests.

**Current status:** Phases 3 and 4 are done, tested with the debug build on an itel A6611L (Android 15). The release build has not run on a phone, because it must be signed first (Phase 6). Phases 5 and 6 need approval. Update this line when a phase is completed.

## 2. Scope

The app does these things and nothing else:

1. Opens the website and keeps Khidmah pages inside the app
2. Shows a loading indicator
3. Uses the Android back button for page history, and exits when there is none
4. Shows an offline/error screen with Retry, and recovers when the connection returns
5. Supports pull-to-refresh
6. Opens other websites in the default browser
7. Hands phone and email links to the phone's own apps
8. Has the Khidmah name, icon and splash screen

Do not build a backend, API, database, login, cart, payment, product management, admin panel or push notifications. Do not redesign the website or alter its content from the app. Do not invent business details, contacts, prices or promotions.

If something outside this list seems necessary, explain why and ask.

## 3. Safety boundaries

**The website is live. Never** change its code, hosting, DNS or database, and never deploy to it.

`/home/johurul/Documents/khidmah-ecommerce-website/` is **read-only reference**:
- Never edit, commit or push there. A push to its `main` branch publishes the live site.
- Do not open its `.env`.
- Copy logo files out of it; never modify the originals.
- If the app needs a website change, report it to the owner.

**Secrets:** never commit, print or log keystores, passwords, tokens or `local.properties`. Do not invent credentials.

**This laptop:** do not modify or delete `~/AndroidStudioProjects/MyApplication` or other projects. Do not clear `~/.gradle`; builds may add to it. Look before creating a directory, and stop if something is already there.

**Ask the owner every time before:** installing software, creating a GitHub repository, pushing, generating a signing key, or uploading anything to Google Play.

## 4. Technology

- Kotlin, Android Views and the system WebView. No Compose, Flutter or React Native.
- Gradle Kotlin DSL with a version catalog and the Gradle wrapper.
- One `app` module and one activity. No dependency injection, ViewModel layers or navigation library.
- Allowed libraries: AndroidX `activity`, `core-splashscreen` and `swiperefreshlayout`, plus standard test libraries. Anything else needs a stated reason and approval.
- `minSdk` 26, `targetSdk` 36. Google Play requires new apps to target 36 or higher.

Pinned versions: Android Gradle Plugin 9.5.3 (it includes Kotlin, so do not add a Kotlin plugin), Gradle 9.6.0, JDK 17, `compileSdk` 36, build tools 36.0.0. Upgrade only for a reason, to stable releases, after checking https://developer.android.com/build/releases/about-agp.

**Keep the laptop light (owner's request).** Android Studio is deliberately not installed; everything builds from the terminal. Install no IDE, plugin, emulator or extra SDK package unless a phase cannot be completed without it. The tools are in `~/Android/jdk-17` and `~/Android/Sdk`.

## 5. App identity

| Item | Value |
|---|---|
| App name | Khidmah |
| Start URL | `https://khidmah.com.bd/` |
| Package name | `bd.com.khidmah.android` (confirmed by the owner; it cannot change after publishing) |
| Internal hosts | `khidmah.com.bd`, `www.khidmah.com.bd` |
| Emblem | `#0ab50c`, on white for the icon and splash |
| Buttons, status bar | `#0b7a0b` (use this one under white text) |
| Accent | `#d40011` |

Make the icon and splash from the emblem, not the wide logo. The best source is `Khidmah Logo with Bengali Watermark.png` in this folder, supplied by the owner; do not edit it. It has a white background, so use white behind the icon and keep the emblem inside the adaptive icon safe zone.

## 6. Implementation rules

**URL handling.** Put the decision in one small pure function with unit tests:

| Link | Action |
|---|---|
| `https` on an internal host | Load in the WebView |
| `http` on an internal host | Load the `https` version |
| `http`/`https` on any other host | Open in the browser |
| `tel:` | Open the dialler with `ACTION_DIAL`, which needs no permission |
| `mailto:` | Open the email app with `ACTION_SENDTO` |
| Anything else, including `intent:`, `file:`, `content:`, `javascript:` | Block |

- Compare the parsed host exactly. Never use `contains` or `endsWith`: `khidmah.com.bd.evil.com` must not pass.
- If no app can handle a link, show a short message instead of crashing.

**WebView security**
- Enable JavaScript: the site's menu and messages need it. Enable DOM storage only when the site needs it.
- Disable file and content access, and never add a JavaScript interface.
- On an SSL error, cancel and show the error screen. Never call `proceed()`.
- Disallow cleartext traffic and mixed content.
- Enable WebView debugging only in debug builds.
- Permissions: `INTERNET` and `ACCESS_NETWORK_STATE` only. Check the merged manifest, because libraries can add more. AndroidX adds `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, which is private to the app and expected.

**Details that are easy to get wrong**
- Targeting API 36 draws the app edge to edge. Apply system bar, cutout and keyboard insets so the site is not hidden.
- Handle back with `OnBackPressedCallback`; `onBackPressed()` is not called when targeting API 36.
- Show the error screen only when the main page fails. A missing image must not replace the page. A website 404 is a page to show, not a connection error.
- `onPageFinished` also runs after a failed load. Do not let it hide the error screen.
- Always stop the loading and refresh indicators, on failure too.
- Pull-to-refresh must not trigger on a pull that starts inside the site's slide-out menu, even when the menu is too short to scroll.
- Open external links with `CATEGORY_BROWSABLE`. Without it, the test phone showed an app chooser instead of the default browser.
- Keep the current page after rotation, and handle the WebView renderer process dying without a crash.

**Code style:** clear names, small functions, and comments that explain why. Keep user-visible text in `strings.xml`. Remove unused code.

## 7. About the website

Checked on 2026-12-31; check again before relying on it.

- It is a preview landing page with sample products. Search, login, cart and ordering show "coming soon"; `/cart/`, `/login/` and `/products/` return 404. These are not app bugs.
- It has no `tel:`, `mailto:` or external links. Test those with instrumented tests or a local page that exists only in debug or test builds. Never ship test pages in the release build.
- A Django shop with login, cart and Cash on Delivery is planned at the same domain. Retest navigation, cookies and forms when it launches.
- `CLAUDE.md` in the website folder describes the plans and brand rules. Its rules apply to the website, not to this app.

## 8. Testing

Test on a real Android phone. Use an emulator only if no phone is available, and say so in the report.

1. App launches
2. Website loads
3. HTTPS works
4. Website navigation works, including the slide-out menu
5. Back button works
6. Pull-to-refresh works
7. External links open in the browser
8. Phone and email links work
9. Offline shows a useful error screen
10. Retry and automatic recovery work
11. No crashes, including rotation and returning from the background
12. SSL errors are not bypassed
13. No unexpected permissions
14. Release build works on the phone

Report each check as **Passed**, **Failed** or **Not tested**, with the device and Android version. Never report a check as passed if it was not run, and never weaken a test to make it pass.

**Lint:** three version notices are expected, because versions are pinned: `OldTargetApi`, `GradleDependency` and `AndroidGradlePluginVersion`. Fix any other warning.

## 9. Commands

Java is not on the system path, so set it first in each terminal:

```bash
export JAVA_HOME=~/Android/jdk-17

./gradlew testDebugUnitTest          # unit tests
./gradlew lintDebug                  # Android lint
./gradlew installDebug               # build and install on the phone
./gradlew assembleRelease            # release APK (unsigned until Phase 6)
./gradlew bundleRelease              # release AAB
```

`adb` is at `~/Android/Sdk/platform-tools/adb`. `local.properties` holds the SDK path and stays out of Git.

## 10. Git, CI and signing

- This is a separate repository from the website. `gh` has two accounts logged in: confirm which to use before creating the repository.
- `.gitignore` must cover `*.jks`, `*.keystore`, `keystore.properties`, `local.properties`, `.idea/` and build output before the first commit.
- `.github/workflows/android-ci.yml` runs on pull requests and pushes to `main`: checkout, JDK, Android SDK, wrapper validation, unit tests, lint, debug APK, upload as an artifact.
- CI uses GitHub-hosted runners, read-only permissions and no secrets. No Docker, and no automatic publishing.
- Generate the upload key only with approval. Keep the key and its passwords outside the repository, and remind the owner to back them up.

## 11. Phases and approval

| Phase | Scope | Then |
|---|---|---|
| 0. Audit | Inspect the laptop | **Stop for approval** |
| 1. Environment | JDK, Android SDK, platform tools, phone USB debugging | Continue to 2 |
| 2. Project | Clean project that builds; confirm the package name first | **Report and stop** |
| 3. Build | Everything in section 2 | Continue to 4 |
| 4. Test | Everything in section 8 | **Stop for approval** |
| 5. GitHub and CI | Repository and workflow | **Report and stop** |
| 6. Release | Version, signing, APK, AAB, README | Continue to 7 |
| 7. Final review | Report and Google Play assessment | **Stop** |

Never pass a stop without the owner's approval. Approval for one phase does not cover the next group. Stop as well if a critical tool is missing.

The final report covers environment and tool versions, project location, architecture, features, test results, GitHub and CI status, APK and AAB locations, signing status and remaining Google Play requirements. Mark each item Completed, Passed, Failed, Not tested or Awaiting owner approval.

## 12. Google Play gate

Never promise approval, and never publish automatically. Before recommending submission, read the current policies again. As of 2026-12-31:

- **Limited functionality:** Play does not allow apps with only limited functionality and content. A website-only app is at risk, and more so while the site is a preview with sample products. https://support.google.com/googleplay/android-developer/answer/9898783
- **Webviews:** showing a website needs its owner's permission. https://support.google.com/googleplay/android-developer/answer/9899034
- **Testing:** personal accounts created after 13 November 2023 need a closed test with at least 12 testers for 14 continuous days. https://support.google.com/googleplay/android-developer/answer/14151465
- **Installing the APK directly:** Google plans wider developer verification from 2027. Check whether it applies. https://developer.android.com/developer-verification

If the current scope is not enough, explain and stop. Do not add features to satisfy the policy without approval.

## 13. Open decisions

Ask the owner; do not decide these silently.

| Decision | Recommendation | Needed before |
|---|---|---|
| Phone for testing | Any phone with Android 8.0 or later | Phase 4 |
| GitHub account, repository name and visibility | Private, on the account that owns the website repository | Phase 5 |
| Who creates and keeps the upload key | Owner keeps it, with an offline backup | Phase 6 |
| Google Play or direct APK | Direct APK until the real shop opens | Phase 7 |
