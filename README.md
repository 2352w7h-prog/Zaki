# ZAKI Pro — Android project

This repository contains the ZAKI Android app source and a GitHub Actions workflow that builds a debug APK.

## Included in this build
- Persian/Dari-oriented voice command flow using Android `SpeechRecognizer`.
- A spoken response using Android TextToSpeech.
- Wake phrase matching for «زکی» / “Zaki” in recognized speech.
- Flashlight toggle, camera launch, gallery picker, volume increase, brightness increase (after user grants special permission), Chrome/browser launch, and opening the dialer for a dictated phone number.
- Foreground microphone service with a persistent notification.
- GitHub Actions workflow to build and upload the APK artifact.

## Important limitations
- `EXTRA_PREFER_OFFLINE` is only a preference. Android's speech service may still require internet or may not provide an offline Persian/Dari model. This build is **not guaranteed fully offline**.
- This implementation continuously restarts Android speech recognition; it is not a dedicated always-on keyword-spotting engine. Battery use and background behavior vary by device and Android/OEM restrictions.
- On Android 14+, microphone foreground-service start and background restrictions apply. Start listening while the app is visible and grant microphone permission.
- The dialer is opened for user confirmation; the app does not place calls silently.
- Screen-off wake-word reliability requires a dedicated on-device wake-word model and device-specific testing. It is not claimed in this build.

## Build
GitHub Actions runs `gradle assembleDebug` on pushes to `main` and manual workflow dispatch. Download the `ZAKI-Pro-debug-apk` artifact from the successful Actions run.
