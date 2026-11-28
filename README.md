# TapLock

A minimal Android app for Google Pixel phones that lets you turn off and lock your display without pressing the physical power button—using an invisible double-tap home-screen widget while keeping fingerprint and face unlock working normally.

## Install on Your Phone

1. Open the **[Releases](../../releases/latest)** page on your Android phone.
2. Download the **`TapLock-*.apk`** file and tap it to install (allow **Install unknown apps** for your browser once if prompted).
3. Open **TapLock** and tap **Open App Info** → **⋮** (top right) → **Allow restricted settings**.
4. Return to **TapLock**, tap **Open Accessibility Settings**, and turn on **TapLock**.
5. Tap **Pin Widget to Home** (or long-press your wallpaper → **Widgets** → **TapLock**) and place/resize the invisible zone over any empty area of your home screen.
6. **Double-tap** inside that zone to lock your display. Single taps do nothing.

## Building a New Release Automatically

Push this repo to GitHub, then either:
- Open the **Actions** tab → **Build & Release TapLock APK** → click **Run workflow** (automatically builds and publishes the `.apk` to **Releases**), or
- Push a version tag (for example, `v1.1`).
