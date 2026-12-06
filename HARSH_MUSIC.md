# Current update: HARSH MUSIC v1.10.0

Liquid Glass is now an explicitly approved fourth theme, with four persisted launcher-icon choices. Removing the app from Recent Apps stops playback and its media notification; Home background listening remains supported. Home Recently Played restores saved local history offline. The intentional startup animation wait is shorter (1000 ms plus 200 ms fade).

Verification: native and engine-free variants each passed 218 tests and lint with zero errors; the final actual Android emulator checks passed. See [VERIFICATION.md](VERIFICATION.md) for exact source/artifact identity, real screenshots and limitations. **The CI debug signer differs from v1.9.1; do not uninstall without backing up data.**

- [Implementation notes](docs/harsh/IMPLEMENTATION-v1.10.0.md)
- [Machine-readable verification](docs/harsh/verification-v1.10.0.json)
- [Actual Android screenshots](docs/harsh/screenshots)
- [Direct v1.10.0 APK](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.10.0/HARSH-MUSIC-v1.10.0-debug.apk)

---

## Previous release documentation (v1.9.1)

# HARSH MUSIC — v1.9.1 reference-theme implementation

This is the existing Kotlin/Jetpack Compose Android application, not a separate demo. Original project and service credits are collected in [Credits](docs/harsh/CREDITS.md); source licences and copyright notices are retained.

Current update details: [v1.9.1 startup, clock, HD-asset and progress implementation](docs/harsh/IMPLEMENTATION-v1.9.1.md).

## Architecture and responsibilities

- `MainActivity`: same Android entry point. Activity-scoped launch state and the persisted appearance are initialized before composition. A short automatic saved-theme launch is distinct from the first-use Get Started entry. The existing shared `SpotifeurModel` and original playback services are retained.
- `HarshExperienceStore`: persists appearance, custom English/Hindi language, onboarding, optional listening preferences and classic-artwork choice. Invalid appearance values safely fall back to Green Dark. Legacy Green Light migrates to Green Dark; explicit Anime/Light choices remain. Existing profile fields are preserved.
- `HarshAppearance.kt`: exactly three explicit Green Dark, Anime Dark and Light colour schemes, including fixed Material colour roles. System wallpaper does not silently recolour the brand.
- `Theme.kt` / `SheetThemeState.kt`: shared interpolated colour transitions; no duplicate navigation trees or new player instances on appearance changes. Animation targets are remembered to avoid restarting the interpolation every frame. Default vinyl mode directly inherits the selected identity rather than silently replacing it with an unrelated album palette. The optional original carousel retains its swipe presentation, but its background also follows the selected identity, not song art.
- `HarshDesignScreens.kt`: appearance cards/subchoices, fixed anime Home banner, real-data Play Now, functional Profile routes, optional UPI QR/deep link/copy ID and Chrome/default-browser website fallback.
- `HomeDiscoveryRepository` / `HomeExplore`: bounded cached preference searches, independent dated metadata, actual chart browse data and actual playlist cards when the provider returns them. A failure/empty response never invents tracks. Ordinary search results are not labelled trending or a verified popularity ranking.
- `RecentLocalMusic.kt`: MediaStore DATE_ADDED ordering mapped to actual accessible device tracks, not an alphabetical list relabelled as recent.
- `HarshPlayerMotion.kt`: actual current-song artwork in a circular presentation with a luminous actual-position/duration progress ring; mini/full saved rotation angles and playback-driven spin/deceleration, lifecycle/visibility gating and reduced-animation handling. Waveform is a lightweight playback-state decoration, not measured audio frequencies. Frame state is consumed in graphics/draw phases rather than invalidating the whole application.
- `FullPlayerContent` / `AnimatedPlaybackControls`: retain existing callbacks for position, duration, seek, queue, shuffle, repeat, favourites, lyrics and menu actions. Default transport uses a circular touch-spring play/pause control; the original carousel presentation remains selectable.
- `Screen`, `AppNavigation`, `MainRootRoutes`, `SpotifeurMain`: add a real Profile destination to existing navigation; the persistent mini-player remains owned by the existing root scaffold.

## Appearance behavior

Fresh profiles default to Green Dark. Exactly three entries are offered in the existing Appearance selector: Green, Anime Dark and Light. The last selected appearance persists on restart. Existing standalone whole-app locale preferences remain separate from the custom English/Hindi experience.

The Purple and Green Home banners use byte-exact original HD uploads; Light retains its unchanged original composite crop. Source hashes and native greeting-overlay details are retained in docs/harsh/asset-provenance-v1.9.1.json. Banner art is independent of current song art. It intentionally remains the same banner when another song plays. Track cards, mini-player and full player use actual source/local artwork.

## Onboarding behavior

The themed first-use entry runs for an incomplete profile. Get Started enables the existing guest flow; users can still sign in through existing account settings. Get Started completes first use; subsequent launches automatically enter Home after the short saved-theme launch. No account, library or playlist data is cleared.

The old welcome modal, Don’t show again checkbox and replay toggle are removed. The app uses a short automatic theme-matched launch and an existing first-use Get Started entry; taste is editable from Settings, not forced at startup.

## Support and external apps

- Website: `https://new-profotilo-flame.vercel.app/`
- UPI ID: `pmharsh@fam`
- QR/deep-link payload: `upi://pay?pa=pmharsh%40fam&pn=Harsh&cu=INR`
- Amount is not prefilled. Users approve payment in their UPI app; no payment credentials or UPI PIN enter HARSH MUSIC.
- No installed UPI app: show a useful QR/copy-ID alternative, not a false payment-success message.
- QR is displayed with a white background/quiet zone; Copy UPI ID sits below it.
- Website prefers Chrome, then the default browser, with an unavailable-browser fallback.

## Build and verification

JDK 21, Android SDK platform 37.0, Build Tools 36.0.0. The full native variant requires the documented checksum-verified runtime input; the engine-free variant is appropriate for UI/local-playback CI only.

```sh
./gradlew --no-daemon -PnativeRuntime=false \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug

./gradlew --no-daemon -PupstreamRuntimeApk=/absolute/path/runtime-carrier.apk \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Current outcomes: [VERIFICATION.md](VERIFICATION.md). A source implementation is not proof that every provider/physical-device scenario has been exercised.

`scripts/capture_screenshots.py` installs the tested engine-free APK into a real API 30 emulator. It creates explicitly labelled local QA tones with distinct embedded artwork; these files are not bundled in the APK or presented as fabricated catalogue music. It checks onboarding, appearance persistence, actual UI navigation, support controls and Android media-session play/pause, and captures actual framebuffer PNGs/player video. Failures retain traceback, UI hierarchy and device logs.

## Remaining physical-device acceptance checklist

Do not assume these passed merely because JVM/build/UI checks pass:

- Long real-provider streaming sessions and account login.
- ARM64 native Spotify playback, Bluetooth/lockscreen controls and phone-specific audio focus.
- Headphone disconnect/resume, background restrictions and battery behavior.
- Downloads, sharing, all queue/playlist mutations and provider-specific lyrics availability.
- Live donation-app handling/recipient verification and actual settlement (no financial transaction is performed by CI).
- TalkBack, large text, landscape, reduced motion and low-end-device performance profiling.

The existing update service now targets only this HARSH MUSIC repository, accepts `harsh-v` numeric tags, and keeps trusted-URL/digest/package/version/signature validation. Visible updater and diagnostic labels use HARSH MUSIC. This is still a debug-signed distribution: an in-place update requires a matching signing key.
