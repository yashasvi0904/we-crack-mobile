# WeCrack for Android

The phone app for [WeCrack](https://wecrack.vercel.app), the exam-preparation tracker.

A real Android app (installable APK) with a launch screen, its own icon, and a **home-screen widget** showing the days left until your exam and how long you studied today.

It is a native shell (Capacitor) that opens the live site, https://wecrack.vercel.app, full screen. So when the website is updated, the app is updated too, with no new install. The widget is native Android code (`android/app/src/main/java/app/wecrack/study/`).

## Get the APK (no Android Studio needed)

1. On GitHub open **Actions → "Build the Android app" → Run workflow** (it also runs by itself when you push).
2. When it finishes (about 5 minutes), open the run and download the artifact **WeCrack-android-apk**. It contains `app-debug.apk`.
3. Copy it to your phone and open it. Android asks to allow installs from that source: allow it once.

## Add the widget

- In the app: Dashboard → **Add widget to home screen** (Android asks you to confirm), or
- Press and hold the home screen → **Widgets** → **WeCrack**. It resizes (2×2 and larger).

Set your exam date on the dashboard first. The widget updates by itself at midnight and whenever you open the app.

## Build it yourself

Needs Node 20, Java 17 and the Android SDK (Android Studio installs them):

```
npm install
npx cap sync android
npx cap open android      # builds and runs from Android Studio
```

or `cd android && ./gradlew assembleDebug` for the APK (in `app/build/outputs/apk/debug/`).

## Publishing on Google Play

The debug APK is for your own phone. For Play Store: create a keystore, sign a release bundle (`./gradlew bundleRelease`), and upload it. Keep the keystore file out of git (it is in `.gitignore`).

## iPhone

An iPhone app and widget need a Mac with Xcode (`npx cap add ios`, then a WidgetKit extension). They can't be built on Windows. Until then, open the site in Safari and use **Share → Add to Home Screen**.

## What lives where

| Thing | File |
|---|---|
| App name, address it opens, splash colours | `capacitor.config.json` |
| Offline page (shown when there is no internet) | `www/index.html` |
| Icon and launch screen sources | `assets/` (regenerate with `npx capacitor-assets generate --android`) |
| Widget look | `android/app/src/main/res/layout/widget_countdown.xml`, `drawable/widget_bg.xml` |
| Widget logic | `WeCrackWidgetProvider.java` |
| How the site talks to the widget | `WeCrackWidgetPlugin.java` and `client/src/lib/native.js` in the main WeCrack repo (https://github.com/yashasvi0904/wecrack) |
