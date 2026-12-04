# HARSH MUSIC v1.8.1 — observed verification

Verification date: **4 December 2026**. This is the existing Android application, not a static mockup or replacement playback demo.

## Exact build and evidence

- Android implementation: `2295240a0d692e93a56ccc2900614c8d5066cfdb`.
- Release: `harsh-v1.8.1`; app version **1.8.0**, version code **32**, package **fr.spotifeur**.
- Subsequent capture/documentation commits do not change the tested Android implementation.

| Check | Actual result | Evidence |
|---|---|---|
| Engine-free build, JVM unit tests and lint | **Success: 190 tests, 0 failures/errors/skips; lint 0 errors, 230 warnings, 16 hints** | [Build](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47310877524) |
| Native-runtime build, JVM unit tests, lint and APK signature | **Success: 190 tests, 0 failures/errors/skips; lint 0 errors, 225 warnings, 16 hints; APK signature verified** | [Native publication](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47310898183) |
| API 30 x86_64 actual-emulator UI/local-audio smoke | **Smoke and artifact-upload steps passed. The later automatic screenshot Git-commit step failed; see below.** | [Real UI run](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47311993711), [machine results](docs/harsh/screenshots/smoke-results.json) |

Lint warnings/hints are retained in the reports; “lint passed” does not mean warning-free. Complete report artifacts are downloadable from the linked Actions runs.

## Real UI checks

The emulator installs the engine-free APK built from the same Android source. It generates **two explicit synthetic local QA audio files**, with distinct embedded cover images, and verifies their actual Android MediaStore rows before opening the app. These are real local audio inputs to the existing player, not mocked playback state, catalogue tracks, or songs bundled into the APK.

- First-use welcome and skippable setup; completed onboarding opens Home without a repeated intro.
- Live rendered Home backgrounds: Anime Dark `#080510`, Green Light `#FFFFFF`, Anime Light `#FAF7FF`, and return to Anime Dark; saved Green selection survives force-stop/relaunch.
- Profile/Appearance/Support navigation, visible payment QR, `pmharsh@fam` and Copy UPI ID confirmation.
- Actual local tone A playback, Android media-session state `3` (playing), pause state `2`, then resume.
- Actual queue transition to local tone B with distinct embedded artwork.
- Persistent mini-player and uninterrupted playing state while navigating and changing all three player appearances.
- Bottom waveform visible UI bounds in all three appearances: `[36,927,444,960]` at the emulator's logical 480×960 resolution.

**Capture-workflow storage caveat:** run `47311993711` completed its actual emulator smoke and artifact-upload steps successfully. Its later `Store the real PNGs and smoke results` step failed while rebasing a concurrent prior screenshot commit. The full workflow therefore reports **failure**, not success. The uploaded, complete v1.8.1 artifact was downloaded and imported byte-for-byte into this repository; the release-evidence workflow independently compares that artifact against the committed files. No UI test was bypassed or relabelled. The storage step is updated to commit only the new capture directory against the latest main rather than rebasing competing binary captures.

Screenshots are actual framebuffer PNGs; [player-motion.mp4](docs/harsh/screenshots/player-motion.mp4) is an actual six-second emulator screen recording. No static prototype images are substituted for runtime evidence. [Media session playing](docs/harsh/screenshots/media-session-playing.txt) / [paused](docs/harsh/screenshots/media-session-paused.txt) show Android playback states, not just changed button labels.

The waveform is **decorative playback-state animation, not audio-frequency measurement**. It is lifecycle gated and does not request a second player or claim microphone/audio-session visualization.

## APK integrity and installation

- File: `HARSH-MUSIC-v1.8.1-debug.apk`
- Size: 80,683,535 bytes.
- SHA-256: `304837a3fd8f572571899a51f1c56381e1f914668deeb9917cbb1658f29a52d2`.
- Signing: verified APK Signature Scheme v2; RSA 2048-bit Android Debug certificate.
- Signer certificate SHA-256: `421b54c6088c9db4ed556a928b3c0d02f8b0744b1330e63e7e9c0f0373e2dfc4`.
- Min SDK 26 (Android 8.0), target SDK 36. The original native Spotify engine is ARM64; do not infer non-ARM64 native support from other shared libraries in the APK.
- Debug-variant distribution, not a Play Store production-signed build. This runner-generated signer differs from the previously delivered build. An in-place upgrade may fail with a signature conflict. **Back up/export first. Uninstalling removes private app data and may remove downloads.** No automated migration between unrelated signing keys is claimed.

## Regressions caught instead of concealed

An earlier smoke checked persisted appearance values but the actual captured Home colours exposed a live-transition bug. `ColorScheme` targets were being recreated during animation; they are now remembered. Default player sheets directly inherit the animated application identity rather than nesting another unstable interpolation. The corrected smoke asserts actual rendered background RGB for Anime Dark (`8,5,16`), Green Light (`255,255,255`) and Anime Light (`250,247,255`), including return to Anime Dark.

An earlier ADB media fixture had only a filename placeholder row for tone A. Synchronous MediaStore scans now wait for real title metadata; the test never injects fake application music records. Visual review then found the bottom waveform had no reserved height. Its player controls now reserve the full content budget, and the emulator asserts the visible waveform's actual UI bounds in all three appearances. The `harsh-v1.8.0.*` redesign candidates are superseded; use `harsh-v1.8.1`.

The bundled QR and the actual captured on-screen QR were independently decoded with OpenCV. Both contain exactly `upi://pay?pa=pmharsh%40fam&pn=Harsh&cu=INR`; this verifies QR encoding, not ownership or successful payment.

## App identity and update safety

Visible update-dialog labels, exported diagnostic-report heading and suggested backup filename use HARSH MUSIC. Unused upstream-credit UI resources were removed; source/repository licence notices remain. The update checker now uses only `Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK`, accepts `harsh-v` numeric version tags and rejects original-project APK URLs. It retains existing digest, archive-version/package and signing validation rather than weakening install safety.

## Preserved code and attribution

The final APK’s ARM64 `liborbit-jni-spotify.so` independently hashes to the pinned `25911630321ee57f033a1191291becbd84a7f266224c2fbb522b3cf1a8659f65`.

All **19 playback files** and all **7 YouTube integration files** were compared byte-for-byte with the original v1.7.1 tree and are unchanged. Playback engines/services and provider integration remain the existing implementation, not a second custom player. GPL licence, copyrights and third-party notices remain in source/repository. Original project attribution is in [README](README.md#credits--licence), [Credits](docs/harsh/CREDITS.md) and [upstream documentation](UPSTREAM_README.md), not a visible in-app upstream Credits page. Technical package identifiers remain unchanged for compatibility.

The Home anime banner is a fixed original bundled illustration. Player artwork comes from the current song or local embedded art/fallback. Ordinary preference searches are not described as verified trending; dated recent metadata is only the matching 90-day iTunes India subset.

## Not verified / physical-device acceptance still required

- ARM64 native Spotify playback/account login and long real-provider streaming sessions. Successful native packaging is not a live Spotify service test.
- Phone Bluetooth, notification/lockscreen/headphone controls, audio focus, interruptions, background restrictions and battery profiling.
- Every queue/playlist mutation, favourites, downloads, sharing and provider-specific lyrics on physical hardware. Existing callbacks are retained; only the explicitly listed runtime actions were exercised here.
- Complete search and all remote catalogue routes during this smoke; live shelves were loaded, but provider availability and content can change.
- TalkBack, large text, landscape layout, low-end phones and reduced-motion behavior on hardware. Source contains lifecycle/reduced-animation handling; this is not a completed device performance audit.
- Launching installed Chrome/UPI applications on a physical phone, actual recipient ownership verification or financial settlement. The test reaches QR/copy; it performs no donation.
- Physical-device update download/installation. Update metadata, trusted asset/page URL restrictions and `harsh-v` tags are covered by unit tests; actual install still requires matching signing certificates. The updater now targets only this HARSH MUSIC repository, never the original project’s distribution.

Historical record: [v1.7.2 verification](docs/harsh/VERIFICATION-v1.7.2.md).
