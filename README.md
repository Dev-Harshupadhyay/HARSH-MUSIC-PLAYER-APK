<p align="center"><img src="docs/harsh/logo.svg" width="112" alt="HARSH MUSIC emblem"></p>
<h1 align="center">HARSH MUSIC</h1>
<p align="center"><strong>Your Music. Your World.</strong><br>Premium welcome experience · Made by Harsh</p>
<p align="center">
  <a href="https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/workflows/build.yml"><img alt="Build, unit tests and lint" src="https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/workflows/build.yml/badge.svg"></a>
  <a href="LICENSE"><img alt="License GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-9B6BDB"></a>
  <img alt="Android 8.0 and newer" src="https://img.shields.io/badge/Android-8.0%2B-17111F">
  <img alt="Kotlin and Jetpack Compose" src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-9B6BDB">
</p>
<p align="center">
  <a href="https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases">APK downloads</a> ·
  <a href="#the-welcome-experience">Welcome experience</a> ·
  <a href="#build-from-source">Build from source</a> ·
  <a href="https://new-profotilo-flame.vercel.app/">Developer portfolio</a>
</p>

---

**HARSH MUSIC is a customization of the existing [Spotifeur](https://github.com/jean-voila/Spotifeur) Android application.** It adds a premium launch experience and developer section without replacing the app's navigation or rewriting its playback engines. Original project attribution and third-party service notices are preserved.

> **v1.8.0 redesign is in verification.** Green/Anime identities, vinyl player and UPI support are implemented; new verification is pending. The previous release remains available.

> **Previous v1.7.2 release:** [Download the APK](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.7.2.3). Native and engine-free builds succeeded; **171 JVM tests passed**, lint reported **0 errors / 213 warnings / 16 hints**, and the real-emulator first-run smoke check passed. [Exact evidence and limitations](VERIFICATION.md).

## New: a more personal first run

- A premium **Welcome to HARSH MUSIC** popup with **Don’t show again** and **Get started**.
- Explicit **English | हिन्दी** chips: highlighted selection, remembered across launches. These control HARSH MUSIC's welcome, setup, discovery and About text; the existing app locale setting remains separate.
- Optional music-language, favourite-artist and mood setup, editable in **Settings → Music preferences**.
- Preference-seeded YouTube Music suggestions and real, dated recent-release metadata from the Apple iTunes India catalogue. Only matched entries from the past 90 days appear as recent releases, newest first; this is not a complete/global latest-song chart.
- **Settings → About HARSH MUSIC** introduces Harsh and explains the app, with original project/service attribution retained.

## The welcome experience

| Detail | Experience |
| :--- | :--- |
| Identity | **HARSH MUSIC** · **MADE BY HARSH** |
| Atmosphere | Premium black and deep-purple gradient |
| Emblem | Custom vector music-note/equalizer logo |
| Message | **WELCOME TO HARSH MUSIC** |
| Tagline | **Your Music. Your World.** |
| Motion | Gentle purple particles, glowing waves, fade and scale entrance |
| Transition | Approximately **2.5 seconds** in the foreground, then a **350 ms crossfade** |
| Language | Explicit **English | हिन्दी** chips with highlighted current selection |

The selected language is remembered for the HARSH MUSIC welcome, popup, taste setup, discovery and About experience. It does not silently change the original app’s separate locale setting.

### Thoughtful startup behaviour

- A genuinely new activity launch shows the welcome. Resuming the existing activity from Recents does not replay it.
- Moving between Home, Search, Library, Settings and other internal destinations does not show another welcome.
- Rotation retains the remaining time and selected welcome language using an activity-scoped `ViewModel` and `SavedStateHandle`.
- Countdown pauses outside the resumed lifecycle. Background animation is disposed while paused.
- Permission prompts and update dialogs wait until the welcome finishes.
- Existing account/home routing remains: first-time users still get the original sign-in/guest choices.

## Screenshots

Real **v1.7.2** emulator captures, not mockups or AI-generated screens.

<table>
<tr><th>Welcome popup</th><th>Optional music taste</th><th>Guest Home</th></tr>
<tr>
<td><img src="docs/harsh/screenshots/welcome-popup.png" width="240" alt="Real welcome popup with checkbox and Get started"></td>
<td><img src="docs/harsh/screenshots/music-setup.png" width="240" alt="Real music-language artist and mood setup"></td>
<td><img src="docs/harsh/screenshots/home.png" width="240" alt="Real guest Home with music discovery"></td>
</tr>
<tr><th>English startup</th><th>हिन्दी startup</th><th>About Harsh</th></tr>
<tr>
<td><img src="docs/harsh/screenshots/welcome-english.png" width="240" alt="English selected on the real purple startup"></td>
<td><img src="docs/harsh/screenshots/welcome-hindi.png" width="240" alt="Hindi selected on the real purple startup"></td>
<td><img src="docs/harsh/screenshots/about-harsh.png" width="240" alt="Real About page with developer introduction"></td>
</tr>
</table>

Captured on **Android 11 / API 30**, using the successfully tested engine-free APK from Android implementation `56026b9`. The capture workflow verifies that later script changes have not changed the Android/build source before reusing that APK. No account, playlists or catalogue songs were fabricated. The unchanged 2.5-second startup timer was used. [Successful capture/smoke workflow](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47295514020) · [Machine-readable results](docs/harsh/screenshots/smoke-results.json) · [All PNGs](docs/harsh/screenshots/).

## Existing music features retained

The existing source for these features is retained—not replaced with demo controls:

- **Spotify, YouTube Music and local music**
- **Sign-in and guest listening**
- **Playlists, search, library, albums and artists**
- **Downloads and offline features**
- **Queue, lyrics and equalizer**
- **Background playback and media controls**
- **Themes, appearance options, backups and diagnostics**

A successful build is not a claim that every provider, account or download has been tested on a physical phone. Service availability can depend on the original project's external integrations.

## Meet the developer

Open **Settings → Developer** for:

- Harsh's customization credit
- [Developer portfolio](https://new-profotilo-flame.vercel.app/), opened in your browser
- Original project and third-party service attribution

Harsh Upadhyay’s [portfolio](https://new-profotilo-flame.vercel.app/) describes him as a BCA student and self-taught full-stack web developer (checked 4 December 2026). HARSH MUSIC's branding/welcome customization is by **Harsh**. The original Spotifeur application and its playback implementation are credited to the upstream project and its contributors.

## Download & install

1. Open [Releases](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases) and download the HARSH MUSIC `.apk` asset.
2. Use an **ARM64 Android 8.0+** phone for the native-engine build.
3. Open the APK in Files. If prompted, allow **Install unknown apps** for your installer.
4. Install and launch **HARSH MUSIC**.

With ADB:

```sh
adb install -r HARSH-MUSIC-v1.7.2-harsh.3-debug.apk
adb shell am start -n fr.spotifeur/.MainActivity
```

**Signature warning:** the original package ID (`fr.spotifeur`) is preserved. A debug APK cannot update an installation signed by a different key. **Back up before uninstalling**—uninstallation deletes app-private data and downloads. This is a debug-variant distribution, not a production-signing-key release.

The original native engine requires the upstream non-debuggable compatibility setting even in the debug variant; that setting has not been loosened.

## Build from source

### Requirements

- JDK **21** with `javac`
- Android SDK platform **37.0**, Build Tools **36.0.0**
- `ANDROID_HOME`, or an untracked `local.properties` with `sdk.dir`
- Internet access to resolve the checked-in Gradle wrapper/dependencies

### Full native-runtime build

The open-source checkout does not contain Spotify's native runtime. The user-selected [Spotifeur v1.7.1 release APK](https://github.com/jean-voila/Spotifeur/releases/tag/v1.7.1) can supply the **unchanged** runtime payload:

```sh
./gradlew --no-daemon \
  -PupstreamRuntimeApk=/absolute/path/Spotifeur-v1.7.1.apk \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Expected source APK SHA-256:

```text
a06ebb501a1a2783c972e75f3d1aebce7ab6571c96c7cc2a70cd9e146c92e1a3
```

The build checks the source APK, embedded engine JAR and native library hashes. It does **not** copy upstream app UI DEX into HARSH MUSIC or alter the engines. The original user-supplied Spotify APKM path remains supported:

```sh
./gradlew -PspotifyArtifact=/absolute/path/spotify-9.2.4.2135.apkm \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

### Engine-free CI/UI build

```sh
./gradlew --no-daemon -PnativeRuntime=false \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

**This mode omits the native Spotify engine.** It is useful for CI and UI verification, not a substitute for full-engine device validation.

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

For a separate test installation without replacing an existing app:

```sh
./gradlew -PnativeRuntime=false \
  -PspotifeurTestApplicationId=fr.spotifeur.harsh.test :app:assembleDebug
```

## Verification & architecture

- Existing **Kotlin + Jetpack Compose** architecture
- Existing **NavHost and settings category routing** preserved
- Activity-scoped welcome state; no new splash activity or duplicate navigation destination
- JVM tests for duration boundaries, default language, toggling and saved-state restoration
- Native-runtime release workflow gates publication on build, unit tests, lint and APK signature verification

Complete source: [browse this repository](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK), [download current source ZIP](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/archive/refs/heads/main.zip), or inspect the [modified-file list](MODIFIED_FILES.txt).

See [actual build/test/lint results](VERIFICATION.md), [implementation and manual device checklist](HARSH_MUSIC.md), and the [release workflow](.github/workflows/publish-harsh.yml). Automated tests are not a replacement for physical-device playback testing.

### Upstream updates

The existing update checker still references the original Spotifeur releases. Those APKs **do not include HARSH MUSIC customizations** and may be signed differently. This project does not silently redirect update traffic to a different service.

## Credits & license

- **Original application:** [Spotifeur · jean-voila](https://github.com/jean-voila/Spotifeur), based on release **v1.7.1**, commit `a03746699354e3d0a577ce36a085732f0d6ff537`.
- **HARSH MUSIC branding, welcome and developer section:** Harsh.
- **Third-party services:** Spotify and YouTube Music names, logos and legal notices remain attributed to their respective owners. This project does not claim affiliation with those services.
- **License:** original [GPL-3.0 license](LICENSE) and copyright notices retained. Native third-party runtime components are not claimed to be authored by Harsh or relicensed by this README.

The complete modified Android source is included here. The [original README](UPSTREAM_README.md) is retained for upstream documentation and attribution.

<p align="center"><strong>MADE BY HARSH</strong><br>Your Music. Your World.</p>
