# Verification record — HARSH MUSIC

## Verified build

- Upstream base: Spotifeur v1.7.1, `a03746699354e3d0a577ce36a085732f0d6ff537`.
- Modified Android source compiled for this release: `433a064`.
- Successful native-runtime build run: https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47280774399
- Successful engine-free CI run: https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47280774391
- Published release: https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.7.1.1

The native-runtime build log reports **BUILD SUCCESSFUL in 5m 46s**, 64 actionable tasks executed. Local attempts in the limited-memory workspace failed/stalled; they are **not** the basis for the success claim. The successful build, tests and lint were run on GitHub Actions. No checks were bypassed to publish the release.

## Results

| Check | Actual result |
| --- | --- |
| `:app:assembleDebug` | Passed, original native runtime included |
| `:app:testDebugUnitTest` | **150 tests, 0 failures, 0 errors, 0 skipped** |
| New welcome tests | 9 passed: 5 timing tests + 4 saved-state/language tests |
| `:app:lintDebug` | Passed; **0 errors, 213 warnings, 16 hints** in the XML report |
| APK signature verification | Passed; APK Signature Scheme v2 |
| Downloaded release checksum | Matches both the release checksum file and GitHub asset digest |
| Embedded engine JAR/native library | Byte-for-byte equal to the original upstream release payloads |

Lint passed but is **not warning-free**. No new welcome-specific issue was present in the lint XML. Existing project Gradle deprecation warnings are also retained in the build log.

## Exact APK

Filename: `HARSH-MUSIC-v1.7.1-harsh.1-debug.apk`

Size: **80,429,327 bytes**

SHA-256:

```text
713033a5631a336763156a584f5fed06e931c440e4025ee3b7c628668bada260
```

Signing certificate SHA-256:

```text
9822a9c263e3693d345e2e682d18958d8feed35525241cd536ac7fa59ce482f6
```

This is a debug-key-signed **debug variant**, not a production-signed release. Following upstream's JNI compatibility setting, the native-runtime debug variant is non-debuggable. Target devices are ARM64 Android 8.0+.

## Runtime provenance / integrity

The user explicitly selected the upstream v1.7.1 release page. Its original APK is used only as a checksum-pinned runtime carrier; HARSH MUSIC is rebuilt from modified source.

| Payload | SHA-256 |
| --- | --- |
| Original Spotifeur v1.7.1 APK | `a06ebb501a1a2783c972e75f3d1aebce7ab6571c96c7cc2a70cd9e146c92e1a3` |
| `assets/spotify-runtime/engine.jar` | `07e86357af88f7d0c7b8448707798d2b8c62551e969a7d2b0fce82522cea3100` |
| `lib/arm64-v8a/liborbit-jni-spotify.so` | `25911630321ee57f033a1191291becbd84a7f266224c2fbb522b3cf1a8659f65` |

Both runtime payloads were compared byte-for-byte between the downloaded HARSH MUSIC APK and original Spotifeur APK after publication. Application/UI DEX is compiled from this repository, not transplanted from the old app.

## Evidence

- GitHub Actions links above are the authoritative build/job records.
- `docs/harsh/verification/` contains the native build's actual log, JUnit XML and lint XML.
- Release assets include the APK and its SHA-256 file.
- Screenshot automation uses the successful engine-free CI APK from the same Android source revision; it does not change the welcome duration, inject pretend music libraries, or redraw the UI.

## Actual UI capture evidence

Run: https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47282874702

Device: Android 11 / API 30, x86_64 emulator. APK: successful engine-free CI build from the same Android source revision as the ARM64 native-runtime release. The engine-free mode is clearly identified; these images are **not evidence of native Spotify playback**.

Real framebuffer PNGs are committed under `docs/harsh/screenshots/`. The images were visually inspected after download and show:

- English welcome with HARSH MUSIC branding, custom music logo, tagline and purple waves/particles.
- Hindi welcome after tapping the language toggle, with the button changed to English.
- Existing account/guest choices following the welcome.
- Successful guest navigation to Home, then Settings → Developer.
- Developer portfolio link and original project/service credits.

No welcome duration override, fabricated music library, screenshot redrawing, or replacement demo application was used. Screenshot automation is a UI smoke capture, not a comprehensive instrumentation/lifecycle test suite.

## Not claimed as tested

A successful build and JVM tests do not validate live Spotify/YouTube account login, online streaming, physical-device downloads, lyrics availability, Bluetooth/cast, background playback, or every OEM's rotation/process-restoration behaviour. The existing engines and feature source remain intact; physical ARM64 device acceptance testing is still required. See the checklist in `HARSH_MUSIC.md`.
