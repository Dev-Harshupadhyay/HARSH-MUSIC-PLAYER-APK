# Current update: HARSH MUSIC v1.10.0

Liquid Glass is now an explicitly approved fourth theme, with four persisted launcher-icon choices. Removing the app from Recent Apps stops playback and its media notification; Home background listening remains supported. Home Recently Played restores saved local history offline. The intentional startup animation wait is shorter (1000 ms plus 200 ms fade).

Verification: native and engine-free variants each passed 218 tests and lint with zero errors; the final actual Android emulator checks passed. See [VERIFICATION.md](VERIFICATION.md) for exact source/artifact identity, real screenshots and limitations. **The CI debug signer differs from v1.9.1; do not uninstall without backing up data.**

- [Implementation notes](docs/harsh/IMPLEMENTATION-v1.10.0.md)
- [Machine-readable verification](docs/harsh/verification-v1.10.0.json)
- [Actual Android screenshots](docs/harsh/screenshots)
- [Native APK ZIP](https://nightly.link/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/artifacts/15945053043.zip)

---

## Previous release documentation (v1.9.1)

<p align="center"><img src="docs/harsh/references/approved-logo.png" width="112" alt="Approved HARSH MUSIC monogram"></p>
<h1 align="center">HARSH MUSIC · v1.9.1</h1>
<p align="center">Your Music. Your World. · Made by Harsh · Existing Kotlin/Compose Android app</p>

## Exactly three themes

- **Spotify UI · Green** — black and neon green; default for a fresh installation.
- **Anime Dark** — black and neon purple.
- **Light Theme** — white/lavender with purple accents.

Select in the existing **Settings → Appearance** / **Profile → Appearance** screen. Selection is saved using the existing preferences and read before app composition. Reopening does not force Green: an explicit Anime Dark or Light choice remains. Legacy Green Light migrates to the requested black/green appearance without clearing preferences, playlists or accounts.

**Song art is not the background theme.** Current thumbnail/title/artist/position reflect the actual song; backgrounds, glow and controls follow the selected identity. This also applies to the retained classic artwork presentation.

## Original references, not replacement artwork

The new Purple anime Home asset is the original **1672×941 PNG**, byte-for-byte; Green is the original **1024×1536 PNG** with its portrait proportions retained inside the existing scrollable header. Neither is recreated, recompressed or upscaled in source. Exact source hashes: [v1.9.1 provenance](docs/harsh/asset-provenance-v1.9.1.json). Light retains its existing original 430×226 pixel crop from the prior Light composite reference; no separate HD Light banner was attached and no higher resolution is claimed.

The native greeting badge now reads the phone's local clock/timezone: Morning 05:00–11:59, Afternoon 12:00–16:59, Evening 17:00–20:59, Night 21:00–04:59. It refreshes on foreground resume and minute/date/time/timezone broadcasts. Only the baked-in greeting is covered by native text; the original anime/artwork layout is retained. Other banner copy remains original English artwork. Play Now dispatches existing real actions.

The selected HARSH MUSIC monogram is used at startup and as the launcher foreground. Green uses a deterministic hue conversion of that same geometry, not a new design or Spotify’s logo. No new AI banner/artwork has been substituted for these uploaded references. The older unused generated banner resource is not displayed.

The references are composite mockups. The app uses native, functional controls, not whole-screen pictures pretending to be an app. Existing Home shelves/order, settings/navigation and services remain. Android layout/available controls are retained: **pixel-for-pixel equivalence to the reference montage is not claimed**. Reference sample songs, playlist counts, crowns and notification functionality are not invented.

## Real playback animation

- Circular mini-player artwork rotates with actual playing state, decelerates on pause and continues its saved angle on resume; covers update with actual track metadata.
- Full player uses current-song circular art and a selected-theme luminous ring driven by **actual position/duration**, not independent decorative rotation. Artwork rotates at approximately 20 seconds per turn; mini/full thumbnails crossfade over 420 ms. The waveform remains lightweight playback-state decoration.
- No second music player, fake progress, sample catalogue or substituted song art.
- Draw/graphics-phase frame work is gated by visibility and resumed lifecycle; disabled animations are respected.
- The waveform is **decorative playback-state animation, not measured audio frequencies**.

The old welcome modal/Don’t show again checkbox is removed. An automatic saved-theme logo startup uses a **1,800 ms foreground budget + 200 ms fade**; the existing first-use entry has Get Started, with no forced taste form. Taste remains editable from Settings. Android’s OS-owned launch splash/icon is distinct from the app-rendered saved-theme startup.

## Download

- [Verified APK release](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.9.1)
- [Complete source ZIP](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.9.1/HARSH-MUSIC-v1.9.1-complete-source.zip)
- [Original runtime screenshots and videos](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.9.1/HARSH-MUSIC-v1.9.1-real-ui.zip)
- [Modified files](MODIFIED_FILES.txt) · [Exact verification](VERIFICATION.md) · [Implementation](HARSH_MUSIC.md)

**ARM64 Android 8.0+**, package `fr.spotifeur`, version **1.9.1 / code 34**. Debug signing may differ from previous builds. Export/back up before uninstalling a conflicting installation; uninstall deletes private data and may remove downloads. Updates are restricted to this HARSH MUSIC repository and still enforce archive/package/version/digest/signature checks.

## Actual installed-app captures

Both native and engine-free builds passed **213 tests**, with zero failures/errors/skips and **zero lint errors** (259 warnings/16 hints each). The actual emulator smoke passed all three force-stop/reopen theme checks, current-song playback/track changes, stable backgrounds, measured artwork motion/freeze/resume, real song-cover changes and playback progress, plus foreground timezone/resume greeting changes. Startup captures reject blank/system starting windows before accepting actual logo frames. [Exact results](VERIFICATION.md).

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
