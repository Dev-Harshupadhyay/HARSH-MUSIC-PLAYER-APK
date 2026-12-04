# HARSH MUSIC — welcome, personalization and discovery

This is a modification of the existing Spotifeur Android application, not a separate demo.
Upstream: https://github.com/jean-voila/Spotifeur
Base commit: `a03746699354e3d0a577ce36a085732f0d6ff537`

## Changes

- Black/deep-purple Compose welcome screen with a custom vector music emblem, matching adaptive launcher icon, soft particles and glowing equalizer waves.
- `HARSH MUSIC`, `MADE BY HARSH`, `WELCOME TO HARSH MUSIC`, and `Your Music. Your World.` branding.
- English by default. Both **English | हिन्दी** selection chips are visible and highlight the current choice. The persisted language controls the custom welcome/popup/setup/discovery/About experience without restarting the timer or changing the original app locale.
- Approximately 2.5 seconds of **foreground/resumed** welcome time, followed by a 350 ms crossfade to the existing app. Existing account/home routing is unchanged, so a new user still sees the existing login/guest choices.
- Activity-scoped `WelcomeViewModel` with `SavedStateHandle`: navigation does not restart the welcome, rotation retains its remaining duration/language, and restoration of a completed activity does not replay it. A genuinely new activity launch gets a new welcome budget. Merely resuming an existing activity from Recents does not replay it.
- Countdown pauses while the activity is not resumed. Infinite glow animation leaves composition in the background; entrance animation cancels while paused. Compose animation APIs respect system animation-duration settings.
- Permission requests and update dialogs wait for completion of the welcome. The existing navigation is placed behind the gate, not changed into a new navigation flow.
- Settings → Developer opens a new category through the **existing** settings category route. It includes the portfolio link, browser-unavailable fallback, customization credit and original project/service attribution.
- Visible application-name strings in English/French, the account heading and player accessibility label are rebranded. Package IDs, data formats, service names, Spotify/YouTube Music logos, legal notices, original license and upstream update metadata remain unchanged.
- New JVM tests cover countdown boundaries, default language, language toggling and saved launch-state restoration. These tests are not device/UI lifecycle tests.

## v1.7.2 implementation

- `HarshExperienceStore`: normalized local JSON preferences; welcome suppression, completion, UI language, up to five artist names, music languages and moods.
- `StartupExperience`: separate welcome dialog with checkbox/Get started and optional skippable profile form. The per-launch popup policy is snapshotted in SavedStateHandle, so toggling it in Settings never interrupts internal navigation.
- `HomeDiscoveryRepository`: bounded/rotating preference-seeded YouTube Music queries and independent iTunes India dated metadata; interleaving, partial failures, positive metadata IDs, no future/undated/older-than-90-day recent releases. Network invalidation cancels iTunes calls, and the model closes the repository.
- `SpotifeurModel`: 30-minute elapsed-time cache and manual refresh; existing playback interfaces only. Settings exposes the editor and About via existing category routes.
- The optional taste form can be skipped from the top or bottom. Preferences remain editable later. UI language is separate from listening language.
- No new global locale or playback-engine implementation. No fabricated catalogue data or blanket “latest music” claim.

Actual automated results and real UI captures: [VERIFICATION.md](VERIFICATION.md). Physical-device checklist below remains unexecuted.

## Native runtime provenance

No playback engine code has been modified. The open-source repository does not itself contain the proprietary native Spotify runtime.

Two checksum-verified inputs are supported:

1. The original user-supplied Spotify Android `9.2.4.2135` APKM, via the existing `spotifyArtifact` property.
2. The **exact upstream Spotifeur v1.7.1 release APK linked by the user**, via the added `upstreamRuntimeApk` property. Its published SHA-256 is checked before extracting the unchanged runtime. The embedded engine JAR and JNI library are checked independently as well. No upstream UI/application DEX is copied into HARSH MUSIC.

The second option is a packaging-input extension, not a playback engine modification or a checksum bypass. The build task does not automatically download binaries. The release workflow explicitly fetches and verifies the pinned public release selected by the user. Native binaries are not committed to Git.

For CI/UI testing, the original `-PnativeRuntime=false` mode is retained. Such APKs do **not** contain the native Spotify engine and must be labelled accordingly. Building the full-engine APK is not proof that account login, streaming, downloads or other network features have been exercised on a physical phone.

The updater still points to the original Spotifeur project's releases; those releases do not contain this customization. Do not install an upstream update expecting it to retain this branding.

## Build requirements

- JDK **21**, including `javac` (not only a JRE).
- Android SDK platform `platforms;android-37.0` and Build Tools `36.0.0`.
- Internet access for the checked-in Gradle wrapper and dependencies.
- `ANDROID_HOME` set, or `sdk.dir` configured in an untracked `local.properties`.

### CI-compatible verification build (no native Spotify engine)

```sh
./gradlew --no-daemon -PnativeRuntime=false \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

### Full native Spotify engine build (artifact required)

```sh
./gradlew --no-daemon -PspotifyArtifact=/absolute/path/spotify-9.2.4.2135.apkm \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Alternatively, supply the verified upstream v1.7.1 release APK:

```sh
./gradlew --no-daemon -PupstreamRuntimeApk=/absolute/path/Spotifeur-v1.7.1.apk \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Expected carrier APK SHA-256:
`a06ebb501a1a2783c972e75f3d1aebce7ab6571c96c7cc2a70cd9e146c92e1a3`.

Original APKM checks and native bootstrap compilation are retained. The native debug build intentionally remains non-debuggable, matching the original project's JNI/CheckJNI compatibility setting.

## Install

1. Back up anything important before replacing an installed app. Application ID is deliberately unchanged: `fr.spotifeur`.
2. Copy the debug APK to an **ARM64** Android **8.0 or newer** phone (API 26+).
3. Open it in Files, allow “Install unknown apps” for that installer when Android asks, then install.
4. Alternatively, with USB debugging enabled:

   ```sh
   adb install -r HARSH-MUSIC-v1.7.2-harsh.3-debug.apk
   adb shell am start -n fr.spotifeur/.MainActivity
   ```

5. If Android reports an incompatible signature, this APK cannot update the already installed upstream/release APK. **Do not uninstall casually**: uninstalling deletes app-private settings/downloads. Export the existing backup first, or build with a separate ID for testing:

   ```sh
   ./gradlew -PnativeRuntime=false -PspotifeurTestApplicationId=fr.spotifeur.harsh.test :app:assembleDebug
   ```

   The separately signed debug APK is not a production signing-key replacement.

## Manual device acceptance checklist (not claimed as executed)

- Force-stop then launch: welcome → existing account/home destination after ~2.5 seconds plus crossfade.
- Tap Hindi, then English; confirm text changes without resetting the timer.
- Rotate halfway through welcome, then after completion: no second full countdown.
- Background halfway through welcome, return: remaining countdown continues; no animated background activity while paused.
- Navigate Home → Search → Library → Settings and back: no welcome.
- Test large font sizes, landscape, screen reader and system animations disabled.
- Settings → Developer → portfolio opens the exact supplied HTTPS URL in the browser.
- First-run media permission appears after welcome; download-notification permission still works.
- Verify login, Spotify (full-runtime build), YouTube Music, playlists, downloads, lyrics, lockscreen/background playback, local files and update behaviour on a real device.

## Licensing

The original `LICENSE` and copyright notices are retained. This distribution remains subject to the upstream GPL-3.0 license. HARSH MUSIC is the requested customization/branding, not a claim that Harsh authored the original Spotifeur engines or third-party services.

See `VERIFICATION.md` in the delivery for the actual build/test/lint outcome and `MODIFIED_FILES.txt` for the file list.
