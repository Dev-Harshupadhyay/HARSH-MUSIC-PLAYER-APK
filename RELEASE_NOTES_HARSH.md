# HARSH MUSIC v1.9.0 · Three reference-based themes

- Exactly three identities: Green/Spotify-style (black + neon green) as the fresh-install default, Anime Dark (black + neon purple), and Light (white/lavender + purple). Existing explicit Anime/Light choices survive updates; old Green Light migrates to the requested black/green design.
- Theme selection is stored using the existing preferences and loaded before app composition. Song art no longer controls the player background, including classic artwork mode.
- Home uses unchanged original pixel crops from the three user-uploaded references. No AI replacement banner artwork. The approved HARSH MUSIC monogram replaces the former logo; the green logo is a deterministic hue conversion of that same geometry, not a different identity. No Spotify logo is used.
- Existing Home shelves, data sources, navigation and player actions remain. Live title/artist/progress/artwork are actual song data; reference sample songs and counts are not fabricated.
- Circular mini-player artwork rotates only during actual playback, decelerates on pause and resumes its angle. Full artwork has a rotating luminous outer ring and a playback-state decorative waveform. Frame work is visibility/lifecycle gated and honours disabled animations.
- The old welcome popup and “Don’t show again” checkbox are removed. A short automatic theme-matched startup uses the saved theme; first-use Get Started remains, without forced taste setup. Taste preferences remain editable in Settings.

The supplied references are composite mockups; only their fixed Home banner regions are used as image assets, not screenshots pretending to be live controls. Background gradients and controls are native Compose. The retained functional Android layout is not claimed to be pixel-identical to the iOS-shaped reference montage.

ARM64 Android 8+. Debug-variant distribution: signer can differ from older builds. Back up/export before uninstalling a signature-conflicting APK; uninstall removes private data. Physical-phone/native Spotify/account/Bluetooth/headphone/audio-focus/performance and donation settlement scenarios must not be assumed verified from build or engine-free emulator checks.

## Observed verification

Both native and engine-free builds passed **192 tests** with zero failures/errors/skips. Lint: **zero errors**, 257 warnings/16 hints in each variant. Actual API 30 emulator smoke passed all three theme force-stop/reopen checks, real local playback/track changes, background independence and measured artwork rotation/freeze/resume (paused artwork pixel delta 0). Source, original runtime captures/videos and exact machine results are attached to this release.

APK SHA-256: `fd62e151521338105d644bea24617ffa72f00a70c87b7702c823f6841b8684c2`.

[Full observed verification and remaining physical-device limits](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/blob/main/VERIFICATION.md).
