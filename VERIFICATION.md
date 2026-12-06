# HARSH MUSIC v1.10.0 — observed verification

## Source and build identity

- PR #1: Liquid Glass, launcher icons and player motion; integrated without replacing main's v1.9.1 player/greeting/HD-asset fixes.
- APK Android source: `2bf629b503ad60753aed38133401d6e907e084e8`.
- Real emulator capture revision: `d473655693c584f43c1ee75e65a069d4b3ad0672`. Android source was compared to the tested APK source before installation and is identical.
- [Native and engine-free build/test/lint run](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47549384439): **both build jobs succeeded**. The UI job in that initial run failed a support-page scrolling assertion, not a build/test/lint task.
- [Final actual Android verification](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47550649845): **success**, using the exact already-tested engine-free APK; no rebuild or older APK substituted.
- Native and engine-free variants each: **218 tests, 0 failures/errors/skips; lint 0 errors, 261 warnings, 16 hints**. Existing warnings remain; this is not a zero-warning claim.

## Bug and behaviour checks

- **PASS:** real Recents UI swipe stopped audio, released the playback service and removed the active media notification. Service, media-session and notification dumps are included in `docs/harsh/screenshots/after-recents-*`.
- **PASS:** pressing Home preserved ongoing audio playback.
- **PASS:** persisted, real recently played tracks restored on Home after a cold offline restart; captions are reachable by scrolling. No fake catalogue entries were added.
- **PASS:** all four themes restored after force-stop; all four launcher selections persisted and resolved to the correct actual enabled launcher alias.
- **PASS:** local audio play/pause/resume, actual progress advancement, paused position freeze, real queue/artwork changes, theme-independent player background, decorative waveform, lifecycle/timezone greeting refresh.
- **PASS:** original uploaded purple/green HD image checksums unchanged; LICENSE unchanged.
- **CHANGED:** deliberate startup animation budget reduced from 1800 ms to 1000 ms, retaining a 200 ms crossfade. This is not a measured one-second full cold-start guarantee.
- Final unmodified emulator evidence: **45 files**. Screenshots show actual installed app views and clearly labelled locally generated QA tones, not production catalogue playback claims.

## Native APK

- App/version: `fr.spotifeur`, `1.10.0`, versionCode `35`, min SDK 26, target 36.
- File size: `85,187,335` bytes. Native ARM64 JNI runtime and engine JAR verified inside the APK.
- SHA-256: `c5d3166fc0c5dafd016c48c6580db278fa069ce76b56f222707a75b97b80ec01`.
- Local `apksigner verify --verbose --print-certs`: **verifies**, v2 signature, RSA 2048 Android Debug certificate.
- Signer certificate SHA-256: `4ca848b7801705561c0e8b1756b8816bab9501285b5d0498d3233cdc5d69e326`.
- [Download native APK directly](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.10.0/HARSH-MUSIC-v1.10.0-debug.apk) · [Published release](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.10.0). No ZIP extraction needed. The original CI artifact remains build provenance; the published APK was copied without rebuilding or re-signing.

## Important remaining limits

**The signer differs from the published v1.9.1 debug APK. Android will reject a direct in-place update of that build. Do not uninstall without a user-managed backup: uninstalling deletes app data. Reliable in-place updates require the original trusted signing key; no original key was available here.** No automatic reset, uninstall or data migration was performed.

Actual UI/playback testing used an Android API 30 x86_64 emulator with an engine-free APK. The native variant was built, unit-tested, linted, and independently signature/package-verified, but physical ARM64/native-provider playback, OEM launcher caching, Bluetooth/audio focus/battery behaviour and UPI settlement remain unverified. Not every latent app bug is claimed fixed.

Historical v1.9.1 verification is preserved in `docs/harsh/VERIFICATION-v1.9.1.md` and its published release. The generic screenshots directory now contains v1.10.0 evidence; do not label it v1.9.1 evidence.

## Published Release Assets

[Publication run 47606890649](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47606890649) succeeded. The release is public, non-draft and marked Latest. Nine uploaded assets include the direct APK, APK checksum, source archive, 45-file UI evidence archive, test/lint reports, verification Markdown/JSON, signature report and aggregate checksums. The public APK was downloaded again and its SHA-256 matched `c5d3166fc0c5dafd016c48c6580db278fa069ce76b56f222707a75b97b80ec01` exactly. Signing compatibility limitations above remain unchanged.
