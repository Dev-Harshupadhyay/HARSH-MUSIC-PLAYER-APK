# HARSH MUSIC · Premium Welcome Edition

A customization of Spotifeur v1.7.1, not a separate demo app.

- Black/deep-purple welcome with custom music emblem, soft particles, animated waves, fade/scale entrance and crossfade into the existing app.
- English/Hindi welcome toggle and “Made by Harsh” credit.
- 2.5-second foreground countdown with saved launch state across configuration changes; no welcome during internal navigation.
- Settings → Developer with Harsh's portfolio and original project/service attribution.
- HARSH MUSIC app label, matching launcher icon, and appropriate in-app branding.

## APK

Signed **debug-variant** APK for **ARM64 Android 8.0+**. The original native Spotify runtime is included unchanged, extracted from the checksum-verified Spotifeur v1.7.1 APK explicitly selected by the user. This is not a production-key-signed release.

Publication is gated on successful APK assembly, JVM unit tests, Android lint and APK signature verification. These checks do not prove that streaming/account flows work on every device; physical-device playback validation is still required.

The original native-runtime compatibility setting makes this debug variant non-debuggable. YouTube Music, local music and existing navigation/playback source code remain in place.

## Installation

Download the `.apk` asset, open it on your phone, and grant the installer “Install unknown apps” permission if Android asks. Verify the adjacent SHA-256 file if desired.

An existing installation signed with a different certificate cannot be updated in place. Back up first; uninstalling removes app-private data/downloads. Package ID remains `fr.spotifeur`.

## Attribution

Based on [Spotifeur by jean-voila](https://github.com/jean-voila/Spotifeur), GPL-3.0. Original license/copyright and third-party service notices are retained. HARSH MUSIC branding and welcome customization are by Harsh. The updater still references upstream releases, which do not contain these customizations.
