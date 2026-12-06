# HARSH MUSIC v1.10.0

Liquid Glass, four launcher-icon choices, a shorter startup animation, and the Recent Apps playback-stop fix.

## Download

In **Assets**, select **HARSH-MUSIC-v1.10.0-debug.apk**. This is the direct installable APK, not a ZIP. Android 8.0+ / ARM64; package `fr.spotifeur`, versionCode **35**. It includes the native runtime.

> **Important signing / data warning:** this is a verified **debug-signed** build, not a stable release-key migration. Its certificate differs from the published v1.9.1 APK. Android will reject a direct in-place update of that APK. Do not uninstall without backing up your data: uninstalling deletes private app data and may remove downloads. Reliable seamless updates require the original trusted signing key. No automatic uninstall or reset was performed.

## What's changed

- Added the explicitly approved fourth **Liquid Glass** appearance; Green, Anime Dark and Light remain available.
- Four persisted launcher choices: Harsh Green, Anime Purple, Glass Note and Aurora Wave.
- Removing the task from **Recent Apps stops audio, the playback service and active media notification**; pressing Home preserves listening.
- **Recently Played** restores real saved history on Home, including after an offline restart.
- Intentional startup-animation wait reduced from 1,800 ms to **1,000 ms**, with the existing 200 ms fade. This is not a measured one-second end-to-end startup guarantee.
- Improved glass heading/control contrast and avoided unnecessary launcher-state writes.
- Retained original HD Home assets and the existing v1.9.1 greeting, real-position ring, player-motion and playback/navigation fixes.

## What was verified

- Native and engine-free build jobs both passed, with **218 tests each**, zero failures/errors/skips.
- Lint: **0 errors**, 261 warnings and 16 hints per variant; not a zero-warning claim.
- Actual Android API 30 emulator checks passed: four themes/icons, local play/pause/resume/progress/queue/artwork, greeting refresh, Home versus real Recents-swipe behaviour, active notification removal and saved offline history.
- **45 original evidence files** are included in the real-UI ZIP.
- APK signature and native runtime packaging verified. **This is the exact already-verified APK, copied without rebuilding or re-signing.**

APK SHA-256:
```text
c5d3166fc0c5dafd016c48c6580db278fa069ce76b56f222707a75b97b80ec01
```

## Other assets

- `complete-source.zip` — source snapshot for this release, including build configuration and legal notices.
- `real-ui.zip` — unmodified emulator screenshots/recordings and diagnostic evidence.
- `test-and-lint-reports.zip` — native and engine-free verification reports.
- `VERIFICATION.md`, `verification-v1.10.0.json`, signature report and SHA-256 files — exact identities and test scope.

The automatically generated GitHub **Source code** archives are not APK installers.

## Remaining limits

Emulator UI/local-audio checks used the engine-free x86_64 variant; QA tones/covers were generated only in the test runner. Physical ARM64/native-provider playback, exhaustive provider downloads, OEM launcher-cache behaviour, Bluetooth/audio focus/battery behaviour and UPI payment completion remain unverified. No universal “all bugs fixed” claim is made.

[README and screenshots](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK#readme) · [Successful actual Android run](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47550649845)
