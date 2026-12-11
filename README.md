# B10 Charging APK & Home-Screen Widget

Lightweight Android wrapper and home-screen widget for `https://radhiozil.github.io/b10-charging/`.

## Features
- **Home-screen widget** styled with a clean white card, B10 + emerald lightning header, kWh, RM cost, session count, and Lifetime kWh.
- **Two-dot toggle** on the top right switches between **Current Calendar Month** (all charging) and **Current TNB Bill Cycle** (home charging).
- **Zero-setup deep-link sync** — tap **Sync widget** inside the web app to push fresh totals straight to the widget via `b10log://sync`.
- **Cloud APK build** via GitHub Actions (no local Android SDK needed).

## Build & Install
1. Push this folder to a new GitHub repo (e.g. `b10-charging-apk`).
2. Open **Actions → Build B10 Charging APK → latest run → Artifacts → `b10-charging-apk`**.
3. Unzip and install `app-debug.apk` on your Android phone.
4. Long-press your home screen → **Widgets → B10 Charging** → drag onto home screen.
5. Open your B10 EV Log web app and tap **Sync widget** in the top bar.
