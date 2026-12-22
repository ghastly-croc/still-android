# Still — Distraction-Free Instagram Client for Android

A lightweight **Kotlin + Jetpack Compose** Android wrapper that turns Instagram web into a true OLED dark, distraction-free client focused strictly on **Messages** and **Reels**.

## What it does
- **Strict Route Guard (`RouteGuard.kt`)**: Allows only `/direct/*`, `/reels/*`, `/reel/*`, and necessary sign-in/2FA flows. Any navigation to Home, Explore, or Stories redirects straight back to your Inbox.
- **Live CSS / JS Stripping (`FocusInjector.kt`)**: Forces true `#000000` OLED black styling, hides Instagram's own navigation bar, removes Stories/Notes, suppresses red notification dots, hides online dots and "Seen" receipts, and strips Reels comment buttons and numeric counts.
- **Native 3-Tab Chrome (`MainActivity.kt`)**: Minimal Jetpack Compose bottom bar (`Messages`, `Reels`, `Focus`).
- **Live Focus Settings (`FocusScreen.kt`)**: Toggle clutter rules, enable **Monochrome Reels**, and switch OLED accent tones (`Pure`, `Sage`, `Ice`, `Amber`) without reloading. Settings persist via `SharedPreferences`.

## Project structure
```text
still-android/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/values/{strings.xml, themes.xml}
        └── java/app/still/client/
            ├── MainActivity.kt
            ├── data/FocusPreferences.kt
            ├── ui/FocusScreen.kt
            ├── ui/StillWebView.kt
            ├── ui/theme/Theme.kt
            └── web/{RouteGuard.kt, FocusInjector.kt}
```

## How to get the APK (no Android Studio needed)
Every push to `main` triggers the **Build Android APK** GitHub Actions workflow:
1. Open the **Actions** tab in this repository.
2. Click the latest **Build Android APK** run.
3. Download the **`still-debug-apk`** artifact, unzip it, and install `app-debug.apk` on your Android phone (you may need to allow "Install unknown apps" for your browser/file manager).
4. Sign in once inside the app — your session cookies stay persisted locally inside the WebView.

## Optional: build locally in Android Studio
1. Open the `still-android/` folder in **Android Studio** (Koala/Ladybug or newer).
2. Let Gradle sync (it will automatically download dependencies and generate the Gradle wrapper if prompted).
3. Connect your Android phone with **USB Debugging** enabled (or pick an emulator).
4. Click **Run** (`app`), or build an APK via **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Maintenance note
Because Instagram periodically updates its web DOM, the selectors in `FocusInjector.kt` rely on semantic attributes (`href`, `aria-label`, `role`) where possible. If a new badge or Stories strip ever appears, you can add a matching selector inside `FocusInjector.buildCss()` and tap **Re-apply rules & reload page** in the Focus tab.
