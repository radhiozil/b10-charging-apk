# B10 Charging APK & Home-Screen Widget

Fullscreen Android Trusted Web Activity (TWA) wrapper and home-screen widget for `https://radhiozil.github.io/b10-charging/`.

## Features
- **True fullscreen native launch (TWA)** — opens with a mint splash screen and zero browser URL bar once Digital Asset Links are hosted.
- **Home-screen widget** with automatic light & dark mode, larger toggle hitbox (tap either the dots pill or the period label), live Android 12+ preview, and last-synced timestamp.
- **Auto & manual widget sync** — automatically updates after saving/editing/deleting a session inside the TWA, or tap **Sync** in the app bar anytime via `b10log://sync`.
- **Adaptive Material You launcher icon** (foreground, mint background, and monochrome).
- **Cloud APK build** via GitHub Actions (no local Android SDK needed).

## One-Time Setup for Fullscreen (No Browser Bar)
Android verifies Trusted Web Activities at the **origin root** (`https://radhiozil.github.io/.well-known/assetlinks.json`), not inside `/b10-charging/`.

1. Create a public GitHub repo named **`radhiozil.github.io`** (with GitHub Pages enabled from `main` branch `/ (root)`).
2. Add an empty `.nojekyll` file at the root (required so GitHub Pages serves `.well-known/`).
3. Add `.well-known/assetlinks.json`:
   ```json
   [
     {
       "relation": ["delegate_permission/common.handle_all_urls"],
       "target": {
         "namespace": "android_app",
         "package_name": "com.radhi.b10charging",
         "sha256_cert_fingerprints": [
           "45:80:B9:F8:7C:E3:8B:85:47:31:5C:D8:53:87:9F:32:74:A6:22:D2:D9:2E:DB:71:1F:FB:8F:FE:5B:27:3C:2C"
         ]
       }
     }
   ]
   ```
4. Confirm `https://radhiozil.github.io/.well-known/assetlinks.json` returns `200 OK` JSON in a browser.

## Build & Install
1. Push changes to `main`.
2. Open **Actions → Build B10 Charging APK → latest run → Artifacts → `b10-charging-apk`**.
3. Unzip and install `app-debug.apk` on your Android phone (if upgrading from v1.x, reinstall and force-stop/reopen Chrome once if the URL bar stays cached).
4. Long-press your home screen → **Widgets → B10 Charging** → drag onto home screen.
