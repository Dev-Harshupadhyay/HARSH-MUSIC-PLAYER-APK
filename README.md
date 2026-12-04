<p align="center"><img src="docs/harsh/references/approved-logo.png" width="112" alt="Approved HARSH MUSIC monogram"></p>
<h1 align="center">HARSH MUSIC · v1.9.0</h1>
<p align="center">Your Music. Your World. · Made by Harsh · Existing Kotlin/Compose Android app</p>

## Exactly three themes

- **Spotify UI · Green** — black and neon green; default for a fresh installation.
- **Anime Dark** — black and neon purple.
- **Light Theme** — white/lavender with purple accents.

Select in the existing **Settings → Appearance** / **Profile → Appearance** screen. Selection is saved using the existing preferences and read before app composition. Reopening does not force Green: an explicit Anime Dark or Light choice remains. Legacy Green Light migrates to the requested black/green appearance without clearing preferences, playlists or accounts.

**Song art is not the background theme.** Current thumbnail/title/artist/position reflect the actual song; backgrounds, glow and controls follow the selected identity. This also applies to the retained classic artwork presentation.

## Original references, not replacement artwork

The three user-supplied originals are preserved in [references](docs/harsh/references). Home banner assets are **lossless original pixel crops**, with source hashes/crop rectangles in [asset provenance](docs/harsh/references/asset-provenance.json). The banner is fixed per theme, never replaced by current song art. It includes the reference’s fixed English banner copy; the Play Now hit target dispatches existing real player actions, not a fake button.

The selected HARSH MUSIC monogram is used at startup and as the launcher foreground. Green uses a deterministic hue conversion of that same geometry, not a new design or Spotify’s logo. No new AI banner/artwork has been substituted for these uploaded references. The older unused generated banner resource is not displayed.

The references are composite mockups. The app uses native, functional controls, not whole-screen pictures pretending to be an app. Existing Home shelves/order, settings/navigation and services remain. Android layout/available controls are retained: **pixel-for-pixel equivalence to the reference montage is not claimed**. Reference sample songs, playlist counts, crowns and notification functionality are not invented.

## Real playback animation

- Circular mini-player artwork rotates with actual playing state, decelerates on pause and continues its saved angle on resume; covers update with actual track metadata.
- Full player uses current-song circular art, luminous rotating outer ring and lightweight playback-state waveform.
- No second music player, fake progress, sample catalogue or substituted song art.
- Draw/graphics-phase frame work is gated by visibility and resumed lifecycle; disabled animations are respected.
- The waveform is **decorative playback-state animation, not measured audio frequencies**.

The old welcome modal/Don’t show again checkbox is removed. A short automatic saved-theme startup appears on launches; the existing first-use entry has Get Started, with no forced taste form. Taste remains editable from Settings. Android’s OS-owned launch splash/icon is distinct from the app-rendered saved-theme startup.

## Download

- [Verified APK release](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.9.0)
- [Complete source ZIP](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.9.0/HARSH-MUSIC-v1.9.0-complete-source.zip)
- [Original runtime screenshots and videos](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.9.0/HARSH-MUSIC-v1.9.0-real-ui.zip)
- [Modified files](MODIFIED_FILES.txt) · [Exact verification](VERIFICATION.md) · [Implementation](HARSH_MUSIC.md)

**ARM64 Android 8.0+**, package `fr.spotifeur`, version **1.9.0 / code 33**. Debug signing may differ from previous builds. Export/back up before uninstalling a conflicting installation; uninstall deletes private data and may remove downloads. Updates are restricted to this HARSH MUSIC repository and still enforce archive/package/version/digest/signature checks.

## Actual installed-app captures

Both native and engine-free builds passed **192 tests**, with zero failures/errors/skips and **zero lint errors** (257 warnings/16 hints each). The actual emulator smoke passed all three force-stop/reopen theme checks, current-song playback/track changes, stable backgrounds, and measured artwork motion/freeze/resume. [Exact results](VERIFICATION.md).

<table>
<tr><th>Green · default</th><th>Anime Dark</th><th>Light</th></tr>
<tr><td><img src="docs/harsh/screenshots/home-green-dark.png" width="230" alt="Actual Green Home"></td><td><img src="docs/harsh/screenshots/home-anime-dark.png" width="230" alt="Actual Anime Dark Home"></td><td><img src="docs/harsh/screenshots/home-anime-light.png" width="230" alt="Actual Light Home"></td></tr>
<tr><td><img src="docs/harsh/screenshots/player-green-dark.png" width="230" alt="Actual Green player"></td><td><img src="docs/harsh/screenshots/player-anime-dark-playing.png" width="230" alt="Actual Anime Dark player"></td><td><img src="docs/harsh/screenshots/player-anime-light.png" width="230" alt="Actual Light player"></td></tr>
</table>

[Actual mini-player motion](docs/harsh/screenshots/mini-player-motion.mp4) · [Actual full-player motion](docs/harsh/screenshots/player-motion.mp4) · [Machine results](docs/harsh/screenshots/smoke-results.json).

Emulator songs are explicitly labelled synthetic local QA tones with distinct embedded covers. They are actual local media inputs to the existing player, never packaged music or invented provider tracks. Engine-free emulator evidence is not native Spotify service validation.

## Existing music and support

Existing search, provider integrations, local files, playlists, queue, supported downloads, lyrics, history and media services remain. Ordinary preference searches are not labelled verified trending; recent-release metadata is a matching 90-day iTunes India subset, not a complete chart.

Optional **Profile → Support Harsh** retains the UPI QR/deep link and Copy UPI ID for `pmharsh@fam`. Verify the recipient before payment. The app never collects a UPI PIN or claims settlement. [Developer website](https://new-profotilo-flame.vercel.app/) uses Chrome/default-browser fallback.

## Build

JDK 21, Android platform 37.0 and Build Tools 36.0.0:

```sh
./gradlew --no-daemon -PnativeRuntime=false :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
./gradlew --no-daemon -PupstreamRuntimeApk=/absolute/path/runtime-carrier.apk :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Native runtime provenance/checksums are documented in the build and [Credits](docs/harsh/CREDITS.md). Physical account/native streaming, Bluetooth, headphones/audio focus, exhaustive download/lyrics/playlist flows, accessibility and performance profiling remain device acceptance work, not implied by build/JVM/emulator results.

## Credits & licence

Based on **[Spotifeur by jean-voila](https://github.com/jean-voila/Spotifeur)** v1.7.1 (`a03746699354e3d0a577ce36a085732f0d6ff537`). [GPL-3.0](LICENSE), original copyrights and third-party notices remain. [Full credits](docs/harsh/CREDITS.md) · [Original documentation](UPSTREAM_README.md).

HARSH MUSIC branding/customization: Harsh Upadhyay. User-provided reference images are retained without claiming authorship. The approved monogram was generated and selected separately by the user. Service names/logos identify their owners; HARSH MUSIC is not Spotify and does not use Spotify’s logo as its identity.
