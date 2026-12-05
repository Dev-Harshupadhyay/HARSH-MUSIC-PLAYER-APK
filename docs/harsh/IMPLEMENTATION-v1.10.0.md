# HARSH MUSIC v1.10.0 — PR #1 integration

## Scope approved by the user

The user explicitly approved retaining Liquid Glass as a fourth appearance and multiple launcher icons, superseding the previous exactly-three-theme constraint. Existing navigation, original HD Home banners, green fresh-install default, saved appearance/preferences, and the single real player are retained.

## Playback lifecycle fix

Previously `SpotifeurPlaybackService.onTaskRemoved()` consulted `keepPlayingInBackground` (default true). Therefore swiping the task out of Recent Apps intentionally left the foreground player and notification running.

Task removal is now an unconditional explicit playback stop. Recovery, preloading and headphone-resume listeners are detached/cancelled before the player is paused, stopped and released. The MediaSession is released, native audio/source resources closed, the foreground notification removed, and the service stopped. Cleanup is shared with `onDestroy()` and nullable handles are cleared to avoid releasing the session twice. No process-kill, app-data reset or download cancellation was added.

Home/screen-off do not invoke this explicit-stop path. The misleading setting that used to allow continuing after dismissal is no longer displayed; the playback page explains the distinction. Its legacy JSON field remains parseable for compatibility.

## Startup and Recently Played

- Deliberate logo animation budget reduced from 1800 ms to 1000 ms; the existing 200 ms transition and configuration/lifecycle-safe saved countdown remain. This is a timing-budget change, not a claim of a measured end-to-end one-second cold start on every device.
- Launcher updates skip unchanged component states instead of issuing four writes on every Activity creation.
- Home Recently Played now subscribes to the existing durable `ListeningHistoryStore`, loaded on IO without waiting for network/account restoration. Most-recent-first distinct real tracks (maximum 12) are registered for existing playback actions. No fabricated tracks or separate history database was introduced.
- The unused duplicate HD image introduced by the PR is excluded; the existing original `harsh_home_purple_hd.png` and green HD image remain unchanged.

## Liquid Glass and launcher integration

- Four selectable, persisted appearances: Green, Anime Dark, Light, Liquid Glass.
- Four actual PackageManager launcher aliases: original, anime_purple, liquid_glass, aurora. Enable destination before disabling old aliases with `DONT_KILL_APP`.
- Alias targets use the actual Activity class, including when a test application ID is used.
- Transparent root scaffolding explicitly inherits `onBackground` so headings do not become black on dark glass. Glass primary/secondary control foregrounds are black for contrast on pale lavender.
- Main's v1.9.1 greeting, real-position ring, playback-motion and startup-capture fixes were retained instead of replacing them with the older duplicate PR implementations.

## Verification design

`.github/workflows/pr-verification.yml` builds/tests/lints the native and engine-free variants before merge. An actual Android API 30 x86_64 emulator installs the engine-free APK and checks all four appearance/icon choices, actual local audio and session state, progress/pause/resume/queue, timezone greeting refresh, real Recents swipe, active notification/service removal, and offline persisted Home recents. QA tones and covers are generated only in the test runner; they are not production catalogue tracks or bundled demo playback.

The original PR had no APK/UI evidence and conflicted with current main. The first integration run passed both builds and all 218 JVM tests per variant, plus the Recents stop checks; it failed its final caption assertion because a card caption was below the viewport. The saved-history screenshot and accessibility tree showed both genuine restored tracks. The final test explicitly verifies accessible artwork metadata, scrolls, then requires the real caption to be visible. No assertion was disabled or test skipped.

See `VERIFICATION.md` and `verification-v1.10.0.json` for final observed results, source revision, artifact identity and remaining physical-device/signing limitations.

The second native/engine-free run again passed builds/tests/lint, while its UI job exposed a pre-existing support-capture scroll assumption (the UPI caption was below the QR). The final capture-only workflow corrects scrolling, verifies both tested build jobs succeeded and proves Android-source identity before reusing their APK. It retains all behaviour assertions.
