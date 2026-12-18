# CineWave Android — Phone + Android TV

A lightweight Android WebView app for the hosted CineWave site. One APK targets both Android phones and Android TV / Google TV. The app loads the live website at launch, so catalogue and website-side updates appear without reinstalling the APK.

## Included
- Phone and TV launcher support in one APK.
- TV D-pad navigation with visible focus styling.
- Full-screen HTML5 video through Android WebChromeClient.
- Hardware-accelerated WebView, cookies, DOM storage and normal WebView caching.
- Back navigation and orientation changes.
- HTTPS-only in-app navigation; unrelated web links open in the device browser.
- GitHub Actions workflow to build and publish the APK as a downloadable workflow artifact.

## Build on GitHub (no local Android SDK required)
1. Create a GitHub repository and push this project to its `main` or `master` branch.
2. Open the repository's **Actions** tab.
3. Select **Build CineWave APK** and choose **Run workflow**, or let the workflow run after pushing.
4. Open the completed workflow run and download the `cinewave-android-debug-apk` artifact.
5. Extract the ZIP; it contains `app-debug.apk`. Transfer it to the phone or TV and install it.

The workflow uses JDK 17, Gradle 8.9, Android SDK Platform 35 and Build Tools 35.0.0.

## Build locally
1. Open this folder in Android Studio.
2. Install Android SDK Platform 35 and Build Tools 35.0.0 when prompted.
3. Sync Gradle and run **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

Command line: `gradle assembleDebug` (requires Gradle 8.9 and Android SDK Platform 35).

## Notes / limitations
- This app is a native Android shell around the hosted website; it does not bundle or host the website or media.
- Website-side changes are reflected when the app loads/reloads the site. Native app changes still require a new APK.
- The website must remain reachable over HTTPS and must itself support the required playback, account/session and responsive layouts.
- The site URL could not be fetched from this build environment, so its current live UI, redirects and playback were not independently verified. Test playback and remote focus on the target devices.
- For public distribution, create a signed release APK/AAB using a private keystore. Do not commit the keystore or passwords to GitHub.
