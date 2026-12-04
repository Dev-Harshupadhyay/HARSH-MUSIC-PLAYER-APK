# HARSH MUSIC v1.8.1 · Green & Anime

Existing Android app redesign; no replacement music engines or fabricated catalogue tracks.

- Default Anime Dark, Anime Light, Green Light and optional Green Dark; persistent identity across screens/dialogs. Green selection initially chooses light mode.
- First-use welcome and skippable music taste setup; completed onboarding bypasses the intro on subsequent launches. Existing data is retained.
- Compact search, fixed original anime Home banner, actual recommendations, catalogue charts/playlists when available, recent history, local music and actual date-ordered Recently Added.
- Dynamic song/embedded local artwork in a vinyl presentation. Real playback controls, resume-preserving rotation, playback-state decorative waveform. Original carousel remains selectable in Appearance.
- Functional Profile tab using existing settings/history routes and the same shared player instance.
- Developer website, optional UPI deep link and payment QR for pmharsh@fam, with Copy UPI ID and external-app fallback. No UPI PIN collection or invented payment confirmation. Verify recipient in your UPI app.

Catalogue labels: ordinary preference-search results are not labelled trending. The chart shelf uses YouTube Music charts and playlist discovery is not claimed as a verified popularity ranking. The dated recent-release shelf remains a matching 90-day iTunes India subset, not a complete latest-song chart.

GPL and original copyright/service notices remain in the source and repository credits. Original native runtime is checksum-pinned and unchanged.

ARM64 Android 8.0+. Runner-generated debug signing certificate may differ from previous builds. Back up before uninstalling conflicting installations; uninstallation deletes private data/downloads.

## Observed verification

- Native-runtime and engine-free Android builds both succeeded; **190 unit tests passed in each**, with zero failures/errors/skips.
- Lint: **zero errors**; native variant 225 warnings/16 hints, engine-free variant 230 warnings/16 hints.
- Actual API 30 emulator smoke passed first-use onboarding/no repeated intro, live rendered colours and restart persistence, support QR/copy, real local playback/media-session play-pause, next/previous track artwork, visible bottom waveform and playback continuity through all three player appearances.
- Actual PNGs, six-second player video and machine-readable results are in the source/release evidence archive. QA tones are explicit generated local test files, not packaged app content or fake catalogue records.
- APK SHA-256: `304837a3fd8f572571899a51f1c56381e1f914668deeb9917cbb1658f29a52d2`.
- Update checks and visible update/diagnostic labels now use HARSH MUSIC; trusted release assets are restricted to this repository. Superseded `harsh-v1.8.0.*` candidates should not be installed.

[Full actual verification](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/blob/main/VERIFICATION.md).

Physical-device native Spotify/account streaming, Bluetooth/headphone/audio focus, exhaustive lyrics/download/playlist flows, accessibility/performance profiling and real UPI-app settlement remain unverified. A build pass or engine-free emulator smoke is not proof of those scenarios.
