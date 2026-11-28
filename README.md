# TapLock

A minimal Android app for Google Pixel phones that lets you turn off and lock your display without pressing the physical power button—using an invisible double-tap home-screen widget while keeping fingerprint and face unlock working normally.

## Install on Your Phone

1. Open the **[Latest Release](../../releases/latest)** page on your Android phone.
2. Download **`TapLock.apk`** and tap it to install (allow **Install unknown apps** for your browser once if prompted).
3. Open **TapLock** and tap **Open Accessibility Settings** → **TapLock**.
4. **If the toggle is grayed out ("Restricted setting"):**
   - Tap the grayed-out toggle once (this makes Android reveal the unlock option).
   - Go back to **TapLock** and tap **Open App Info** (or open **Settings → Apps → See all apps → TapLock**).
   - Scroll down near the bottom of **App info** and turn on **Allow restricted settings** *(on older Android versions, tap **⋮** in the top-right corner → **Allow restricted settings**)*, then confirm with your fingerprint or PIN.
   - Return to **TapLock** → **Open Accessibility Settings** → **TapLock** and turn **Use TapLock** on.
5. Tap **Pin Widget to Home** (or long-press your wallpaper → **Widgets** → **TapLock**) and place/resize the invisible zone over any empty area of your home screen.
6. **Double-tap** inside that zone to lock your display. Single taps do nothing.

## Automatic Releases

Every push to `main` automatically builds and updates **`TapLock.apk`** under **Releases**.
