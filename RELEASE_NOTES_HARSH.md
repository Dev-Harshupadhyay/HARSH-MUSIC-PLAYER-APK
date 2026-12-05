# HARSH MUSIC v1.10.0

- Retain Liquid Glass as an approved fourth theme and four selectable launcher icons.
- Fix audio and notification continuing after the task is swiped out of Recent Apps; preserve Home/screen-lock background listening.
- Restore Home Recently Played from saved real history offline.
- Reduce intentional startup wait and avoid unnecessary launcher-state writes.
- Fix Liquid Glass heading/control contrast; preserve v1.9.1 player/greeting fixes and original HD banners.
- Both build variants: 218 passing tests, lint zero errors; final real Android UI/local-playback checks passed.
- Debug-signed APK: signing certificate differs from v1.9.1; an in-place update is not supported without the original signing key. Back up data before any user-chosen uninstall.

---

## Previous release notes

# HARSH MUSIC v1.9.1 · Local-time greeting & playback-synced vinyl

- Existing Kotlin/Compose app updated in place; same navigation, playback engine, libraries, search and download architecture.
- Selected-theme HARSH MUSIC logo on cold launch: 1,800 ms foreground budget plus 200 ms fade; existing first-use Get Started and user settings preserved.
- Home greeting uses current phone clock/timezone: Morning 05:00–11:59, Afternoon 12:00–16:59, Evening 17:00–20:59, Night 21:00–04:59. Foreground resume and minute/date/time/timezone broadcasts refresh the native badge. No polling/frame animation for the clock.
- Purple anime Home uses the original uploaded 1672×941 PNG byte-for-byte, not an upscale or AI recreation. Green uses the original 1024×1536 PNG without stretching; portrait art stays portrait in the existing scrollable header. Existing Light artwork is preserved; its original reference only provides a 430×226 banner crop, and no standalone HD Light image was supplied. It is not represented as new HD art.
- Only circular song artwork rotates, ~20 seconds per revolution, with smooth stop/resume and 420 ms actual-artwork crossfade. The outer ring now reads real playback position/duration, including seek; it no longer spins independently as fake progress.
- Exactly the existing Green, Anime Dark and Light themes remain. Saved selection is restored, never replaced by Hindi/artist preferences. Frame animation is visibility/lifecycle-gated; disabled system animations are respected.

Verification reports and real captures will identify their source revision. Build/JVM tests/lint do not certify physical-device or live provider/native Spotify playback. Engine-free emulator playback uses clearly labelled generated LOCAL QA tones, never fake catalogue tracks in production.

ARM64 Android 8+. Debug-variant distribution: CI debug signer may differ from an older APK. Back up/export first; uninstalling a signature-conflicting install removes private data. No app data reset or credential changes are part of this update. Music availability and permitted use remain subject to provider/rights-holder terms.

## Observed final verification

Native and engine-free builds each passed **213 tests**, zero failures/errors/skips; lint **0 errors, 259 warnings, 16 hints**. Real API 30 emulator verification passed startup-logo captures in all three themes, theme force-stop restore, actual timezone/resume greeting refresh, local playback/progress and real artwork rotation/freeze/resume/song change. Live/native provider and physical-device playback remain unverified.

APK SHA-256: `c7c5024f3fe3da88b5292e451e379bd352a65358a4e6ed0215c7c3ee28f651fa`.

[Exact results, screenshots and limitations](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/blob/main/VERIFICATION.md).
