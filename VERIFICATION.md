# HARSH MUSIC v1.7.2 — actual verification

Verified on 4 December 2026. Android implementation: `56026b9e23c9d2f61d14b027fe163930b8dd97ee`; release tag: `harsh-v1.7.2.3`. Later capture-script/documentation commits do not change the Android application source.

## Build, tests and lint

| Check | Actual result | Evidence |
|---|---|---|
| Native-runtime APK assemble, JVM tests, Android lint | **Succeeded** | [Native publish run 47293999387](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47293999387) |
| Engine-free APK assemble, JVM tests, Android lint | **Succeeded** | [Build run 47293995628](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47293995628) |
| Native JVM test reports | **171 tests; 0 failures; 0 errors; 0 skipped** | [JUnit XML](docs/harsh/verification/) |
| Native lint report | **0 errors; 213 warnings; 16 hints** | [Lint XML](docs/harsh/verification/lint-results-debug.xml) |
| APK cryptographic verification | **Verified; v2 signature; one Android Debug RSA-2048 signer** | `apksigner verify --verbose --print-certs` |

The lint warnings remain; this is not a warning-free build. [Native build log](docs/harsh/verification/native-build.log).

New JVM tests cover preference defaults, normalization, serialization/persistence, seed selection/rotation, dated release filtering, independent partial failure, interleaving, refresh caching, explicit language selection, popup restoration and per-launch policy.

## Published APK

[Release and source](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.7.2.3)

- Asset: `HARSH-MUSIC-v1.7.2-harsh.3-debug.apk`
- Version: `1.7.2`; version code `28`; package `fr.spotifeur`
- Size: **80,527,039 bytes**
- SHA-256: `8e663e86afd225c0ea808fc3cc53a8d0b8fa72f2897c45fb7abdbecb8701d4f4`
- Signer certificate SHA-256: `8cb4297cf904dfb1ede1838e0d8b1755046d2e4625f0899daf3b28fdbc6f1a9f`
- Android 8.0+; ARM64 required for the Spotify native runtime. Native compatibility remains non-debuggable.

This runner-generated debug certificate differs from the prior HARSH APK and from upstream. Do not promise an in-place update. Back up before uninstalling: uninstallation deletes app-private data/downloads.

## Preserved engines and attribution

Byte comparisons against upstream v1.7.1 found **no changes** in the 19 playback source files or 7 YouTube implementation files. The APK runtime payload hashes match the pinned upstream carrier:

- `assets/spotify-runtime/engine.jar`: `07e86357af88f7d0c7b8448707798d2b8c62551e969a7d2b0fce82522cea3100`
- `lib/arm64-v8a/liborbit-jni-spotify.so`: `25911630321ee57f033a1191291becbd84a7f266224c2fbb522b3cf1a8659f65`

Existing navigation, account/guest routing and legal credits remain. New discovery calls the existing search/playback interfaces; it does not replace either engine.

## Real UI smoke check

**Passed** on an Android 11 / API 30 x86_64 emulator using the tested **engine-free** UI APK. [Successful workflow 47295514020](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47295514020) · [Machine-readable smoke results](docs/harsh/screenshots/smoke-results.json) · [Actual PNG captures](docs/harsh/screenshots/).

Verified via UI interaction and persisted preferences:

- Popup checkbox, Get started, Hindi music language, Arijit Singh artist and Chill mood saved.
- Existing Continue without an account flow reaches Home with real catalogue suggestions.
- Explicit Hindi selection during the unchanged timed welcome is remembered.
- Don’t show again survives fresh launches; the short startup remains separate.
- About switches explicitly between English and Hindi.
- Re-enabling the popup does not interrupt internal settings navigation; its policy is snapshotted for the next fresh launch.
- Music preferences remain reachable for editing; profile survives repeated fresh launches.

Android APK source is `56026b9`; capture-script revision is `8d8961c` (reported as `source_revision` in the JSON). The workflow verifies zero diff in Android/build inputs before using the already-tested APK. The first attempt stopped because automation tapped the existing switch’s non-clickable text; the successful rerun taps its actual switch. No app behavior was changed for captures.

## Catalogue and privacy scope

- Songs are live preference-seeded YouTube Music results, not verified “latest releases.”
- The separate recent-release shelf uses iTunes India metadata. Only positive-ID, dated songs within the past 90 days, excluding future dates, qualify. This is a matching subset, not a comprehensive latest-song chart. Empty/error states are explicit.
- An iTunes release is metadata, not a fabricated playable URI: the user chooses an actual recording found through the existing YouTube search flow.
- Optional languages/artists/moods are stored locally. Search seeds are sent to the corresponding catalogue providers. The iTunes client checks offline state, cancels invalidated connections and is closed with the model.
- Harsh's BCA/student and self-taught full-stack developer bio was checked against the [user-provided portfolio](https://new-profotilo-flame.vercel.app/) on 4 December 2026.

## Not established by these checks

No physical-phone playback, Spotify login, full streaming sessions, downloads, or complete provider availability were tested. Engine-free emulator captures establish UI behavior, not native Spotify playback. Current external catalogue results may vary or be unavailable. The original updater still points to upstream releases, which do not contain these customizations.

[Prior v1.7.1 verification record](docs/harsh/VERIFICATION-v1.7.1.md).
