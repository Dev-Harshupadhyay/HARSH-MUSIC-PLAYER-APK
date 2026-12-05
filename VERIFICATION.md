# HARSH MUSIC v1.9.1 — observed verification

Date: 4 December 2026. Existing Kotlin/Compose app, package `fr.spotifeur`, version **1.9.1**, code **34**. Tested Android revision/tag **baf7fa4 / harsh-v1.9.1**. Final capture-script revision **821e4b5** is byte-identical to that tag for Android/build source; subsequent changes store evidence/docs only.

| Check | Observed result | Evidence |
|---|---|---|
| Engine-free assemble/unit tests/lint | **PASS: 33 suites, 213 tests, zero failures/errors/skips; lint 0 errors, 259 warnings, 16 hints** | [47330569924](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47330569924) |
| Native assemble/unit tests/lint/signature | **PASS: 33 suites, 213 tests, zero failures/errors/skips; lint 0 errors, 259 warnings, 16 hints; signed APK verified** | [47330574284](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47330574284) |
| Real API 30 emulator, including validated startup captures | **PASS: actual local playback, greeting/timezone/resume, themes, artwork and progress checks** | [47333129928](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47333129928) |

Lint is not warning-free. These are observed completed runs, not source-only assertions. The local sandbox attempt produced no usable Gradle output and was stopped; it has no attached Android device or `/dev/kvm`. All successful builds and real emulator checks above ran in CI.

## Startup and original assets

- Logo startup: configured **1,800 ms foreground budget + 200 ms fade**, 400 ms entrance. Existing first-use Get Started, activity recreation state and saved appearance remain.
- Final startup PNGs show the actual approved logo in all three selected themes, not blank OS starting windows. They are raw **480×960** Android framebuffer captures via `adb exec-out screencap -p`, never generated mockups/upscaled images.
- Purple source PNG: **1672×941**, byte-identical to attachment `file_0000000041488211be18fe4615ed6ebb.png`; SHA-256 `5470e7867e9ff3ecd01917c4dc660fa7377339a356c8e730dd18f5478b148eef`.
- Green source PNG: **1024×1536**, byte-identical to attachment `file_0000000057c88211bf9ac49fb8038aa0.png`; SHA-256 `02fa2102073d1340cb4d7acfb41315609a2f289c7ec7ec341c1b10c7653a439a`. Full portrait proportions retained in the same scrollable Home header; no stretch or AI recreation. This header is taller than the previous landscape crop.
- Light preserves the existing **430×226** original-reference crop. No new standalone HD Light banner was supplied; it is not upscaled or represented as standalone HD.
- The native greeting covers the baked greeting only. Original anime art/other English copy remains. Welcome poster and phone-screen collage are design references, not full-screen pictures substituting for UI.
- Android OS-owned launch splash is separate from the app-rendered logo budget; physical-device system transitions/timing are not measured here.

## Greeting and theme checks

- Unit coverage: just before/at 05:00, 12:00, 17:00, 21:00, midnight, every minute in a day, same-instant timezone differences and clock-boundary refresh.
- Actual foreground emulator timezone change: **Afternoon → Night → Afternoon**, without app relaunch. Foreground resume refresh also passed.
- Green, Light and Anime Dark each survived force-stop/reopen. No repeated first-use or Don't show again checkbox.
- Hindi/singer/music-language preferences round-trip without changing any manually selected theme in unit tests. Source has no preference-to-theme auto assignment.
- Actual Home background RGB samples: Green `[0,8,4]`, Light `[252,248,255]`, Dark `[5,2,12]`.

## Actual local playback and animation

The emulator plays two clearly labelled generated **LOCAL QA tones** with different embedded covers. These are actual MediaStore inputs to the existing player, not packaged sample songs or invented provider tracks. Native Spotify is not available in this engine-free x86_64 emulator.

- MediaSession reported playing state `3`, paused state `2`, and resumed playback.
- Artwork pixel delta: **24.545469 playing / 0.000000 paused / 11.222425 resumed**. The paused artwork freezes after deceleration; real motion returns on resume.
- Actual playback position advanced **1550 ms** over the measurement interval. Paused playback position stayed frozen.
- Ring uses the same actual position/duration providers as existing player progress; JVM tests cover actual ratios, seek in both directions, unknown duration, clamping and large values. No independently spinning fake-progress ring.
- Actual local queue changed A → B; cover-region delta **63.197541** confirms a changed thumbnail. Theme background sample stayed exactly unchanged.
- Playback/current song persisted across navigation and all three theme appearances. Support QR/copy remained reachable.
- Full-player and mini-player videos are actual emulator screen recordings. Waveform is explicitly decorative playback-state motion, not FFT.
- Rotation implementation is ~20 seconds/turn, with a 380 ms velocity tween and 420 ms artwork crossfade. Pure timing/identity rules are JVM-tested; frame gating is source-verified. Device battery/GPU profiling and exhaustive crossfade/angle-continuity instrumentation are not claimed.

## Exact capture paths

All files are under `docs/harsh/screenshots/`:

- Startup: `startup-anime-dark.png`, `startup-green-dark.png`, `startup-anime-light.png`.
- Home: `home-anime-dark.png`, `home-green-dark.png`, `home-anime-light.png`.
- Timezone change: `home-timezone-refreshed.png`.
- Playing: `player-anime-dark-playing.png`.
- Paused: `player-anime-dark-paused.png`, `player-paused-still.png`.
- Resumed: `player-resumed-one.png`, `player-resumed-two.png`.
- New actual song art: `player-next-local-artwork.png`.
- Additional player themes: `player-green-dark.png`, `player-anime-light.png`.
- Motion videos: `player-motion.mp4`, `mini-player-motion.mp4`.
- Raw results: `smoke-results.json`, `media-session-playing.txt`, `media-session-paused.txt`.

## APK integrity and install safety

- File: `HARSH-MUSIC-v1.9.1-debug.apk`; size **85,177,746 bytes**.
- SHA-256: `c7c5024f3fe3da88b5292e451e379bd352a65358a4e6ed0215c7c3ee28f651fa`.
- APK Signature Scheme **v2**, RSA 2048 Android Debug certificate.
- Signer SHA-256: `1865707625027b7464f93c20f00b0a2c60fa7d68faa0641d03ace9eb8181a1b4`.
- ARM64, min SDK 26, target SDK 36. Native engine JAR and JNI hashes match the existing pinned carrier exactly.
- **This signer differs from v1.9.0.** In-place install may be rejected for signature mismatch. Export/back up before choosing to uninstall; uninstall removes private app data/downloads. No credential/data reset or automatic uninstall is part of this implementation.

[Permanent release](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.9.1).

## Earlier attempts and honest limits

Initial compile attempt `37c7760` hit a nested Compose implicit-scope `maxWidth` error; fixed in `3e6892d`. The next native run passed 212/213 tests and exposed a wrong test expectation: midnight UTC is **16:00 PST, afternoon**, not evening. The fixture was corrected in `baf7fa4`; production greeting windows were already correct. No tests were removed/disabled.

Initial emulator run `47331841075` passed its general smoke but visual review found startup PNGs taken before the logo drew. Those startup frames are **not** final proof. Capture `47333129928` supersedes them, uses standard Android framebuffer capture, waits for first logo rendering and rejects blank startup frames in every theme.

All 19 playback-package files and all 7 YouTube-integration files are unchanged from v1.9.0. Only presentation/UI, tests, resources and release/capture documentation workflows changed. Shared engine/navigation and existing user stores remain.

**Not verified:** physical device/native Spotify/account streaming; live YouTube audio streaming; physical Bluetooth/headphone/lockscreen/audio-focus scenarios; exhaustive seek/download/lyrics/share/playlist/account operations; TalkBack, large fonts, landscape, low-end-device GPU/battery profiling; UPI-app settlement. Successful native packaging is not native playback validation. No “fully working on every device” claim is made.

[Implementation](docs/harsh/IMPLEMENTATION-v1.9.1.md) · [Machine report](docs/harsh/verification-v1.9.1.json) · [Previous v1.9.0 record](docs/harsh/VERIFICATION-v1.9.0.md) · [Credits](docs/harsh/CREDITS.md) · [LICENSE](LICENSE).
