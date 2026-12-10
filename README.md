# Sat Nav

A very simple, big-button sat nav app for Android (built for a Samsung Galaxy S21), made for someone who isn't tech savvy.

- **Home screen:** four big "My places" buttons. Tap to go there; press and hold to set the name and address. Saved on the phone, so they work with no signal.
- **Type or say an address:** search box with a microphone button.
- **Start driving:** opens Google Maps with spoken turn-by-turn directions on the quickest route.
- **Show me route choices:** opens Google Maps' route overview so you can pick another route.

## Install on a phone

On the phone, open https://github.com/penfild01302/sat-nav/raw/main/download/SatNav.apk to download the app, open it, and allow installs from this source when asked. Google Maps must be installed.

## Offline

Download offline maps once in Google Maps: profile picture > Offline maps > Select your own map.

## Build

Needs JDK 17+, Gradle 8.9+ and the Android SDK (platform 35). Run `gradle assembleDebug`; the APK is in `app/build/outputs/apk/debug/`.
