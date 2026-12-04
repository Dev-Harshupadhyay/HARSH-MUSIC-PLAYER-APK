# HARSH MUSIC v1.9.1 — implementation notes

Existing branch: `main`. Android implementation/tag: `baf7fa4` / `harsh-v1.9.1`. Version 1.9.1, code 34. This updates the existing Kotlin/Jetpack Compose application in place.

## Inspection and retained architecture

Inspected `MainActivity`, `WelcomeScreen`, `HarshExperienceScreen`, `HarshExperienceStore`, `HarshAppearance`, `HarshThemeBackdrop`, `HarshDesignScreens`, `FullPlayerContent`, `HarshPlayerMotion`, existing timer/profile/motion tests and the existing real-emulator capture workflow before editing.

The shared model, queue, playback service, data sources, provider integrations, navigation tree, downloads and library stores remain. No second app/player, mock catalogue, account reset or new hosted backend. All 19 files under the playback package and all 7 YouTube integration files remain unchanged from v1.9.0. Presentation callbacks continue to use the existing player.

## Startup

`WelcomeTiming.DURATION_MS` is now 1,800 ms, with a 200 ms outgoing crossfade. Only resumed/foreground time consumes the budget. The existing activity-scoped saved-state timer preserves remaining time through configuration recreation; returning from an ordinary backgrounded activity does not restart onboarding.

The repository-approved HARSH MUSIC logo fades in and scales from 92% to 100% in 400 ms, using the saved theme supplied before composition. Completed first use stays completed; the existing Get Started entry remains for genuinely incomplete setup. No new popup or checkbox. Android's OS-owned launch splash/icon is distinct from the application-rendered 1.8-second startup and may have device-specific timing/appearance.

## Clock-based greeting

`HomeGreeting.kt` contains a pure `LocalTime` boundary function and a clock-injectable entry point for JVM tests. Production calls `Clock.systemDefaultZone()` afresh rather than retaining an old timezone or formatting UTC.

- 05:00 inclusive → Morning; 12:00 → Afternoon; 17:00 → Evening; 21:00 → Night.
- Native text/emoji overlays only the original greeting badge; anime art, title, music tagline and button art remain original.
- Event-driven `TIME_TICK`, `TIME_SET`, `TIMEZONE_CHANGED`, `DATE_CHANGED`, plus lifecycle resume refresh.
- Receiver registered while started, removed on stop/disposal; no infinite animation or second-by-second timer for a minute-precision greeting.

## Original image integrity

- Purple: `app/src/main/res/drawable-nodpi/harsh_home_purple_hd.png` is the original third attachment, **1672×941**, byte-for-byte. SHA-256 `5470e7867e9ff3ecd01917c4dc660fa7377339a356c8e730dd18f5478b148eef`.
- Green: `harsh_home_green_hd.png` is the original fourth attachment, **1024×1536**, byte-for-byte. SHA-256 `02fa2102073d1340cb4d7acfb41315609a2f289c7ec7ec341c1b10c7653a439a`.
- Green retains its portrait aspect ratio inside the same scrollable Home header rather than being stretched or cropping away lettering/character. The header is consequently taller than the old small landscape crop; Home section order/navigation is unchanged.
- Light: existing `harsh_reference_banner_light.png`, **430×226**, preserved unchanged from the original Light composite reference. No standalone HD Light banner was supplied in the new attachments. This is an original source crop, not upscaled/recreated art, and is not claimed to be standalone HD.
- Welcome poster and prior phone-screen collage remain design references, never full-screen images pretending to provide interactive controls. Existing approved HARSH MUSIC logo and three global palettes remain.
- Machine provenance: `docs/harsh/asset-provenance-v1.9.1.json`. Android may optimize resource packaging; original source files remain unchanged.

## Player motion and actual progress

- `HarshMotion.REVOLUTION_MS = 20_000`: full-speed linear angular progression; elapsed-frame safety cap prevents a background gap causing a large jump.
- Only the circular artwork uses rotation; the screen/background is never rotated.
- Existing 380 ms velocity tween decelerates/accelerates around pause/resume; angle state is not keyed to `playing`, and does not reset on pause or track-art changes.
- Full and mini-player art now crossfade over 420 ms with an identity of `(song.id, actual artwork URI)`, including late thumbnail updates and same/null-URI song changes.
- The outer ring is no longer an independently rotating 258-degree decorative arc. It starts at -90 degrees and renders `clamp(position / duration) × 360` degrees from the SAME position/duration providers used by the existing seekbar. Unknown/invalid duration yields zero, never invented progress.
- Theme-owned glow/ring colour remains stable across songs; waveform remains explicitly decorative, not FFT/audio analysis.
- Frame clocks run only for visible/resumed artwork and stop once paused velocity settles. Hidden/background velocity snaps to zero; system-disabled animations stop the repeating motion.

## Theme and discovery independence

Existing Green, Anime Dark and Light options remain at Settings/Profile → Appearance. The existing persisted profile controls startup, Home, player and other themed screens. No update forces an explicit saved choice to Green. Hindi/music-language/singer/mood preferences only affect discovery; they never assign appearance. New tests round-trip each selected theme after changing Hindi/singer preferences.

## Tests and evidence

Both native and engine-free assemble/unit/lint commands completed successfully: **213 JVM tests each**, zero failures/errors/skips; lint **0 errors, 259 warnings, 16 hints** each. CI run IDs: engine-free `47330569924`, native `47330574284`.

New coverage includes all greeting edges to nanosecond precision, midnight, same-instant timezone differences, boundary refresh and every minute in a day; 20-second linear rotation, pause/deceleration/resume rules, artwork identity changes, actual/clamped/unknown-duration/seek progress; and theme/music-preference independence. Existing tests were retained and startup expectations updated to the requested 1,800 ms budget.

Initial CI caught a nested Compose receiver-scope compile error, fixed in `3e6892d`. The next run caught an incorrect test fixture expecting evening at 16:00 PST; corrected to afternoon in `baf7fa4`. Production local-time boundaries were already correct; no tests were removed or disabled. Only later successful runs are deliverables.

The local 2 GB/no-KVM sandbox did not provide usable Gradle output and has no attached device; that attempt was stopped. Successful builds/reports and actual emulator checks run in CI. Detailed current measurements, capture paths and device limitations are recorded in root `VERIFICATION.md` and `docs/harsh/screenshots/smoke-results.json` once final capture evidence is stored.

Native runtime packaging is not native account playback validation. Physical phone, live YouTube/native Spotify/account streaming, Bluetooth/headphones/audio-focus, exhaustive downloads/lyrics/playlist operations and battery/accessibility profiling remain unverified unless explicitly listed in the observed report. The signed debug APK's certificate differs from v1.9.0; an in-place install requires matching signer. Export/back up before any user-chosen uninstall, which deletes private app data.
