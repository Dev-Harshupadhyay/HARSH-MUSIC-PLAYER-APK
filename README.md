<p align="center"><img src="docs/harsh/logo.svg" width="104" alt="HARSH MUSIC"></p>
<h1 align="center">HARSH MUSIC</h1>
<p align="center"><strong>Your Music. Your World.</strong><br>Made by Harsh · Android · Kotlin + Jetpack Compose</p>

## Green or Anime. Your choice.

- **Anime Dark** by default: cinematic black/plum surfaces, purple controls and an original fixed anime Home banner.
- **Anime Light**: bright lavender/white surfaces with the same working features.
- **Green UI**: clean original HARSH MUSIC identity; selecting it initially opens **Green Light**. Green Dark is also available.
- Change the entire experience in **Profile → Appearance**. Your last choice survives restart; system wallpaper does not silently recolour it.

## Music first

A compact search bar, fixed Keep Listening banner and real music shelves—not a page of introductory copy. Recommendations use optional language/artist/mood preferences. Recently played, accessible local tracks, date-ordered Recently Added, playlists and catalogue charts appear when actual data is available.

The Home banner is decorative and fixed. Track cards, the mini-player and full player use actual source/local artwork. Ordinary search suggestions are not mislabelled as verified trending music; dated recent-release metadata is a matching iTunes India subset from the past 90 days, not an exhaustive latest-song chart.

## A player that feels alive

Circular vinyl artwork rotates with real playback, decelerates on pause and resumes without resetting its angle. The waveform follows playback state; it is deliberately **not** claimed to measure audio frequencies. Frame animation is visibility/lifecycle gated and respects disabled animations.

The existing shared playback implementation continues to own play/pause, seek, queue, shuffle, repeat, favourites, lyrics, supported downloads and background playback. A persistent mini-player stays above Home/Search/Library/Profile navigation. The original artwork carousel remains available through Appearance.

## Welcome once, then your music

An animated first-use welcome, explicit **English | हिन्दी** selection, optional **Don’t show again**, and skippable music-taste setup. Completed onboarding opens the app directly on later launches without clearing libraries or settings. An explicit About option can request a single replay. Custom English/Hindi text does not silently change the existing whole-app locale preference.

## Optional developer support

**Profile → Support Harsh** contains a UPI payment link, scannable payment QR and **Copy UPI ID** directly below it. UPI ID: `pmharsh@fam`. Donations are optional; users enter an amount and approve it in their own UPI app. Verify the recipient before approving. HARSH MUSIC never asks for a UPI PIN or claims unverified payment success.

[Harsh’s website](https://new-profotilo-flame.vercel.app/) opens through Chrome with a default-browser fallback.

## Download and source

- [APK release](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.8.1)
- [Complete source ZIP](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.8.1/HARSH-MUSIC-v1.8.1-complete-source.zip)
- [Main-branch source ZIP](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/archive/refs/heads/main.zip)
- [Modified-file list](MODIFIED_FILES.txt)
- [Implementation details](HARSH_MUSIC.md)
- [Actual verification and limitations](VERIFICATION.md)

Native runtime: **ARM64 Android 8.0+**, package `fr.spotifeur`. Debug-variant distribution. A runner-generated signing certificate may differ from previous APKs. **Back up before uninstalling a conflicting installation**: uninstallation removes private app data/downloads.

## Actual screenshots and animation

Captured from the actual API 30 emulator, not UI mockups. Automated smoke passed onboarding, live rendered theme colours/restart persistence, support QR/copy, real local play/pause and track changes, visible waveform bounds, and uninterrupted playback while changing player appearances. See [the exact results and limitations](VERIFICATION.md).

<table>
<tr><th>Anime Dark</th><th>Green Light</th><th>Anime Light</th></tr>
<tr><td><img src="docs/harsh/screenshots/home-anime-dark.png" width="230" alt="Actual Anime Dark Home"></td><td><img src="docs/harsh/screenshots/home-green-light.png" width="230" alt="Actual Green Light Home"></td><td><img src="docs/harsh/screenshots/home-anime-light.png" width="230" alt="Actual Anime Light Home"></td></tr>
<tr><td><img src="docs/harsh/screenshots/player-anime-dark-playing.png" width="230" alt="Actual Anime Dark local playback"></td><td><img src="docs/harsh/screenshots/player-green-light.png" width="230" alt="Actual Green Light local playback"></td><td><img src="docs/harsh/screenshots/player-anime-light.png" width="230" alt="Actual Anime Light local playback"></td></tr>
</table>

[Watch the actual emulator player animation](docs/harsh/screenshots/player-motion.mp4) · [Appearance and support captures](docs/harsh/screenshots/) · [Machine-readable smoke results](docs/harsh/screenshots/smoke-results.json)

Player captures use explicitly labelled synthetic **local QA tones** with distinct embedded covers. These exercise real local playback; they are not fabricated catalogue songs and are not included in the distributed app. The emulator uses an engine-free build, not the ARM64 Spotify native runtime.

## Build

JDK **21**, Android SDK platform **37.0**, Build Tools **36.0.0**, `ANDROID_HOME` and Internet access for Gradle dependencies.

```sh
# Engine-free UI/local playback verification
./gradlew --no-daemon -PnativeRuntime=false \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug

# Full native variant, with the checksum-verified runtime input
./gradlew --no-daemon -PupstreamRuntimeApk=/absolute/path/runtime-carrier.apk \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`. Runtime input provenance and licences: [Credits](docs/harsh/CREDITS.md). Existing alternative `-PspotifyArtifact=/absolute/path/spotify.apkm` packaging remains supported.

## Credits & licence

Original Android application: **[Spotifeur by jean-voila](https://github.com/jean-voila/Spotifeur)**, based on v1.7.1 (`a03746699354e3d0a577ce36a085732f0d6ff537`). This repository modifies that application rather than replacing its playback engines. **[GPL-3.0 licence](LICENSE)**, original copyrights and third-party source notices are retained. [Full credits, service attribution and runtime provenance](docs/harsh/CREDITS.md) · [Original documentation](UPSTREAM_README.md).

HARSH MUSIC branding and customization: **Harsh Upadhyay**. Green UI is design-inspired; the app is not Spotify and does not use Spotify’s logo as its own identity. Service names/logos identify their respective services. The bundled anime banner is an original AI-generated illustration, separate from provider album artwork.

The update checker is restricted to this HARSH MUSIC repository and supports `harsh-v` version tags. Package/version/digest/signature checks remain enforced; future APKs still need a matching signing key for an in-place upgrade. Physical-device streaming/account/Bluetooth/download scenarios must not be assumed verified merely from build/JVM/emulator checks.
