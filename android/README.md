# Truck Simulator — Android app

This Android Studio project wraps the deployed Truck Simulator in a full-screen, landscape WebView.

## Included
- Landscape and immersive full-screen presentation; keeps the display awake.
- Hardware-accelerated WebView for the game's WebGL renderer.
- Optional touch driving controls for steering, throttle, brake, gear changes, Jake brake, and camera.
- Android Back sends Escape to the game's menu.
- Retry screen when the game server cannot be reached.

## Build
Requires JDK 17, Android SDK Platform 35, Build Tools 35.0.0, Gradle 8.9, and Android Gradle Plugin 8.7.3.

From this directory, run:

    gradle --no-daemon assembleDebug

APK output:

    app/build/outputs/apk/debug/app-debug.apk

## Important
This APK loads the game from https://truck-simulator-custom.vercel.app/ and therefore requires an internet connection. It is a WebView-based Android app, not a fully offline port. Actual WebGL performance depends on the Android device and its GPU/WebView version.
