# HARSH MUSIC v1.9.0 — observed verification

Date: 4 December 2026. Package `fr.spotifeur`, version **1.9.0**, code **33**. Tested implementation/tag revision **8e04153**, tag `harsh-v1.9.0`; later screenshot/documentation changes do not alter tested Android code.

| Check | Observed result | Evidence |
|---|---|---|
| Engine-free build/unit tests/lint | **192 tests, zero failures/errors/skips; lint 0 errors, 257 warnings, 16 hints** | [47320378059](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47320378059) |
| Full native build/unit tests/lint/signature | **192 tests, zero failures/errors/skips; lint 0 errors, 257 warnings, 16 hints; APK signature verified** | [47321147874](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47321147874) |
| Actual API 30 emulator | **Success, including artifact storage; actual theme, local playback and frame-motion assertions passed** | [47321736668](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47321736668) |

Warnings/hints remain; lint is not warning-free. Full reports are uploaded to the linked Actions runs. Three outdated startup-duration assertions were caught in the initial native attempt `47320251399` after shortening the automatic launch from 2500 to 900 ms; the assertions were updated to the new timer behavior, not removed. Only the later successful native build is the deliverable.

## Actual UI behavior checked

- Fresh install uses Green/black, with no Don’t show again checkbox.
- Green, Light and Anime Dark each survive force-stop and reopening; no repeated first-use entry.
- Actual Home background samples are Green `[0,8,4]`, Light `[252,248,255]`, Anime Dark `[5,2,12]`.
- Support QR and copy remain reachable.
- Local tone A plays, pauses and resumes; Android media-session states report playing (`3`) and paused (`2`).
- Full-artwork region pixel-difference measurements: **27.0644 playing**, **0.0000 paused**, **11.0892 resumed**. The test asserts motion while playing/resumed and a frozen paused image, not merely a changed icon.
- Actual local queue reaches tone B with its different embedded art. A background sample is exactly unchanged across tone A → B.
- Navigation/theme changes retain the real current track and playing media-session state.
- Bottom waveform is visible in all three player appearances; mini-player and full-player motion are recorded.

See [machine results](docs/harsh/screenshots/smoke-results.json), [playing media session](docs/harsh/screenshots/media-session-playing.txt), and [paused media session](docs/harsh/screenshots/media-session-paused.txt).

The smoke creates two explicit synthetic **local QA tones**, with separate embedded covers and actual MediaStore metadata. It uses the existing local playback pipeline and Android media-session state. These are not fabricated catalogue tracks or media bundled into the distributed APK. The emulator has no ARM64 Spotify native engine.

Screenshots are actual framebuffer PNGs. `mini-player-motion.mp4` and `player-motion.mp4` are actual emulator recordings, not recreated animation clips. Waveform is playback-state decoration, not live frequency measurement. Source gating checks visibility, resumed lifecycle and disabled animations; physical-device battery/performance profiling is not claimed.

## Reference asset integrity and visual scope

- Original user files: `docs/harsh/references/{green,light,dark}.png`.
- `asset-provenance.json` records each original SHA-256 and crop rectangle.
- Each bundled banner was compared pixel-for-pixel against that original crop with NumPy: all three are identical. No AI alternative was substituted.
- Crop sizes are 428×222 (Green), 430×226 (Light), 408×215 (Dark), exactly the resolution present in the uploaded composite. No imaginary higher-resolution source is claimed.
- Fixed banner text remains the original English text baked into those crops. The native Play Now hit target routes existing actions.
- Approved logo geometry is unchanged; the Green treatment is a deterministic hue shift. No Spotify logo is used.
- Background gradients/glow are native theme-owned rendering, not song-derived palettes. Existing Home shelf order and controls are retained. **This is not a claim of pixel-identical layout/UX reproduction of the composite reference images.** Nonexistent premium/notification functions and sample playlist counts are not added.
- Native Android OS-owned splash/icon behavior is separate from the app-rendered saved-theme startup. The saved profile is loaded synchronously before composing main/startup UI; device-specific system launch transitions still need physical testing.

## APK integrity

- File: `HARSH-MUSIC-v1.9.0-debug.apk`
- Size: 81,484,733 bytes
- SHA-256: `fd62e151521338105d644bea24617ffa72f00a70c87b7702c823f6841b8684c2`
- Verified APK Signature Scheme v2, RSA 2048 Android Debug certificate.
- Signer SHA-256: `828b9572671c233836b2c5691328c4ec4cf9cff362053658a19c73869768bda7`
- ARM64 native runtime, min SDK 26, target SDK 36. Successful packaging does not validate live account/service availability.

Debug signer can differ from older delivered APKs. An in-place update can fail due to signature conflict. **Export/back up before uninstalling; uninstall removes private data/downloads.** Existing updater digest/package/archive-version/signature protections remain; no migration between unrelated signing keys is claimed.

## Music functionality and remaining device acceptance

All 19 existing playback files and all 7 YouTube integration files are byte-identical to v1.8.1 (and to the original v1.7.1 tree). UI callbacks still use the shared player, not a second instance. Artist/song/position/artwork remain actual metadata. Playlists, taste preferences, accounts and libraries are not reset by theme changes.

Not verified by this smoke: physical native Spotify/account login/streaming; Bluetooth/headphones/lockscreen/audio focus; exhaustive search/download/share/favourite/lyrics/playlist mutations; TalkBack/large text/landscape/low-end phones; battery profiling; external browser/UPI-app launch and donation settlement. QR/copy support is retained, not a financial transaction. No claim is made that every supported Android device has been tested.

Original source/legal/service notices remain in [Credits](docs/harsh/CREDITS.md), [LICENSE](LICENSE) and the corresponding source files; no visible upstream Credits page is introduced. Historical v1.8.1 record is retained separately.
