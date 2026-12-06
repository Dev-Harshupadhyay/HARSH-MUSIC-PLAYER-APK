<p align="center">
  <img src="docs/harsh/readme/hero.png" width="100%" alt="HARSH MUSIC v1.10.0 — Your Music. Your World. Made by Harsh. Android music player built with Kotlin and Compose.">
</p>

<p align="center">
  <strong>Local listening. Expressive themes. One real music player.</strong><br>
  <strong>HARSH MUSIC</strong> · Built with <strong>Kotlin</strong> &amp; <strong>Jetpack Compose</strong>.
</p>

<p align="center">
  <a href="#download--installation">Download APK</a> ·
  <a href="#four-looks-one-library">Screenshots</a> ·
  <a href="docs/harsh/SCREENSHOTS.md">Full gallery</a> ·
  <a href="VERIFICATION.md">Verification</a> ·
  <a href="#build-it-yourself">Build</a>
</p>

---

## ⚡ Built with

<table>
  <tr>
    <td align="center"><img src="docs/harsh/readme/tech/kotlin.svg" width="400" alt="Kotlin logo — KOTLIN, language"><br><strong>KOTLIN</strong> · App logic</td>
    <td align="center"><img src="docs/harsh/readme/tech/jetpackcompose.svg" width="400" alt="Jetpack Compose logo — JETPACK COMPOSE, native UI"><br><strong>JETPACK COMPOSE</strong> · Native screens</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/harsh/readme/tech/android.svg" width="400" alt="Android logo — ANDROID, mobile platform"><br><strong>ANDROID</strong> · Android 8.0+</td>
    <td align="center"><img src="docs/harsh/readme/tech/gradle.svg" width="400" alt="Gradle logo — GRADLE, build tooling"><br><strong>GRADLE</strong> · Build, test &amp; lint</td>
  </tr>
</table>

<p align="center"><strong>MEDIA3 / EXOPLAYER</strong> &nbsp;•&nbsp; <strong>COROUTINES &amp; FLOW</strong> &nbsp;•&nbsp; <strong>MATERIAL 3</strong> &nbsp;•&nbsp; <strong>JDK 21</strong></p>

---

## ✨ What's new in v1.10.0

| Update | What it means |
| :--- | :--- |
| **Liquid Glass** | A fourth, saved appearance with dark violet scenery and translucent surfaces. |
| **Four launcher icons** | Choose Harsh Green, Anime Purple, Glass Note or Aurora Wave independently of the app theme. |
| **Stop means stop** | Removing HARSH MUSIC from **Recent Apps** stops audio, the playback service and its media notification. Pressing Home keeps music playing. |
| **Recently Played, restored** | Home loads real saved listening history after a restart, including offline. |
| **A shorter welcome** | The intentional logo-animation wait is **1,000 ms + 200 ms fade**, down from 1,800 ms + fade. Actual launch time depends on the device. |
| **Polished glass contrast** | Readable headings and control foregrounds, with existing playback, greeting and original HD-banner fixes retained. |

No account, playlist, taste or appearance reset was introduced. Fresh installations default to **black + neon green**; a saved theme remains selected when reopening.

<a id="four-looks-one-library"></a>

## 🎨 Four looks, one library

**These are actual installed-app screenshots, not UI mockups.** Tap an image to open the original capture.

<table>
  <tr>
    <th>Green · fresh-install default</th>
    <th>Anime Dark · neon purple</th>
  </tr>
  <tr>
    <td align="center"><a href="docs/harsh/screenshots/home-green-dark.png"><img src="docs/harsh/screenshots/home-green-dark.png" width="270" alt="Actual Home screen in black and neon-green theme"></a></td>
    <td align="center"><a href="docs/harsh/screenshots/home-anime-dark.png"><img src="docs/harsh/screenshots/home-anime-dark.png" width="270" alt="Actual Home screen in Anime Dark theme with the original purple banner"></a></td>
  </tr>
  <tr>
    <th>Light · white & lavender</th>
    <th>Liquid Glass · frosted violet</th>
  </tr>
  <tr>
    <td align="center"><a href="docs/harsh/screenshots/home-anime-light.png"><img src="docs/harsh/screenshots/home-anime-light.png" width="270" alt="Actual Home screen in Light theme"></a></td>
    <td align="center"><a href="docs/harsh/screenshots/home-liquid-glass.png"><img src="docs/harsh/screenshots/home-liquid-glass.png" width="270" alt="Actual Home screen in Liquid Glass theme"></a></td>
  </tr>
</table>

Change the look at **Profile → Appearance** or **Settings → Appearance**. The launcher-icon selector is on the same page. Music-language and artist preferences do not change the global theme.

### The player, in motion

<table>
  <tr><th>Green player</th><th>Liquid Glass player</th></tr>
  <tr>
    <td align="center"><a href="docs/harsh/screenshots/player-green-dark.png"><img src="docs/harsh/screenshots/player-green-dark.png" width="270" alt="Green player with real local QA-track artwork and playback position"></a></td>
    <td align="center"><a href="docs/harsh/screenshots/player-liquid-glass.png"><img src="docs/harsh/screenshots/player-liquid-glass.png" width="270" alt="Liquid Glass player with a real position ring and readable playback controls"></a></td>
  </tr>
</table>

- **Your current song:** actual artwork, title, artist, queue and playback position.
- **Smooth artwork motion:** playing rotates the circular cover; pause decelerates and holds its angle; resume continues it.
- **An honest progress ring:** driven by real position and duration, not a fake timer.
- **Theme-owned backgrounds:** changing songs does not recolour the selected identity.
- **Lifecycle-aware animation:** visibility, foreground lifecycle and disabled animations are respected.
- **One playback engine:** no second player or bundled demo catalogue. The waveform is decorative playback-state animation, **not measured audio frequencies**.

[Watch mini-player motion](docs/harsh/screenshots/mini-player-motion.mp4) · [Watch full-player motion](docs/harsh/screenshots/player-motion.mp4) · [All four player appearances](docs/harsh/SCREENSHOTS.md#player-appearances)

### Personal touches that stay saved

<table>
  <tr><th>Choose your launcher icon</th><th>Recently Played · offline restart</th></tr>
  <tr>
    <td align="center"><a href="docs/harsh/screenshots/app-icon-aurora.png"><img src="docs/harsh/screenshots/app-icon-aurora.png" width="270" alt="Appearance settings showing the four launcher-icon choices with Aurora Wave selected"></a></td>
    <td align="center"><a href="docs/harsh/screenshots/recently-played-offline-visible-titles.png"><img src="docs/harsh/screenshots/recently-played-offline-visible-titles.png" width="270" alt="Real saved local QA tracks restored in Recently Played after an offline restart"></a></td>
  </tr>
</table>

The greeting follows the phone's local time and timezone and refreshes on resume/time changes. The anime Home banner stays fixed; it is not taken from the current song. The original uploaded Purple **1672 × 941** and Green **1024 × 1536** assets are preserved byte-for-byte. Light retains its existing **430 × 226** reference crop; no HD upgrade is claimed. [Asset provenance](docs/harsh/asset-provenance-v1.9.1.json).

<a id="download--installation"></a>

## 📥 Download & installation

| Item | Link / details |
| :--- | :--- |
| **Current verified native APK** | [Download v1.10.0 APK directly](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.10.0/HARSH-MUSIC-v1.10.0-debug.apk) |
| **Release Assets** | [Open v1.10.0 release](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.10.0) · choose `HARSH-MUSIC-v1.10.0-debug.apk`; no ZIP extraction needed. |
| **Complete source / evidence** | [Source ZIP](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.10.0/HARSH-MUSIC-v1.10.0-complete-source.zip) · [Real UI ZIP](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/download/harsh-v1.10.0/HARSH-MUSIC-v1.10.0-real-ui.zip). These are not installers. |
| **Compatibility** | Android **8.0+**, ARM64 device; package `fr.spotifeur`. |
| **Build identity** | v1.10.0 · versionCode **35** · debug-signed · native runtime included. |
| **Screenshot evidence** | [45 unmodified evidence files](docs/harsh/screenshots) · [Browse the gallery](docs/harsh/SCREENSHOTS.md). |
| **Previous published release** | [v1.9.1 archive](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/releases/tag/harsh-v1.9.1), **not the current v1.10.0 APK**. |

> [!WARNING]
> **Check signing before installing.** The v1.10.0 CI debug certificate differs from the published v1.9.1 certificate. Android will reject a direct update of that APK. Reliable in-place updates require the original trusted signing key. **Do not uninstall without a backup: uninstalling deletes private app data and may remove downloads.** No automatic uninstall or data reset is performed.

The current download is a **published GitHub Release Asset**, not a temporary CI ZIP. Publication copied the exact already-verified APK without rebuilding or re-signing. It remains **debug-signed**, not a stable release-key migration. [Publication verification](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47606890649).

<details>
<summary><strong>APK checksum and signing identity</strong></summary>

File size: **85,187,335 bytes**. Signature independently checked with `apksigner`: verifies using APK Signature Scheme v2, RSA 2048 Android Debug certificate.

```text
APK SHA-256
c5d3166fc0c5dafd016c48c6580db278fa069ce76b56f222707a75b97b80ec01

Signer certificate SHA-256
4ca848b7801705561c0e8b1756b8816bab9501285b5d0498d3233cdc5d69e326
```

</details>

## ✅ Verified, with clear limits

| Check | Observed result |
| :--- | :--- |
| Native + engine-free debug builds | Both succeeded. |
| Unit tests, **each** variant | **218 passed** · 0 failures · 0 errors · 0 skipped. |
| Lint, each variant | **0 errors** · 261 warnings · 16 hints. |
| Real Android emulator | All four themes/icons persisted; actual local play/pause/resume, queue/artwork and progress checks passed. |
| Recent Apps removal | Actual UI swipe stopped audio, playback service and active media notification. Home preserved playback. |
| Saved history | Real Recently Played entries restored after an offline cold restart. |
| Native APK integrity | Signature verified; ARM64 JNI runtime and engine JAR present. |

**Evidence, not a blanket “fully tested” claim.** Screenshots use an Android API 30 x86_64 emulator and the engine-free APK. `UI test tone A/B` and their covers are generated local QA media, **not production catalogue entries and not bundled in the app**. Native-provider playback on a physical ARM64 phone, OEM launcher caching, Bluetooth/audio focus/battery behaviour and UPI payment completion remain unverified.

- [Full verification and known limits](VERIFICATION.md)
- [Native / engine-free build jobs](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47549384439) — both build jobs passed; that run's initial UI capture failed a scroll assertion.
- [Successful final Android check](https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK/actions/runs/47550649845) — reused the exact tested APK after proving Android-source identity.
- [Machine-readable report](docs/harsh/verification-v1.10.0.json) · [Raw smoke results](docs/harsh/screenshots/smoke-results.json)

## Your existing music workflow

Search, provider integrations, local files, playlists, queue, supported downloads, lyrics and listening history remain part of the existing app. Provider availability and account/network requirements still apply. Taste-based suggestions are not claimed to reproduce YouTube's personalized feed; playlist URL import is a local copy, not guaranteed live synchronization. Recent-release discovery is a matching iTunes India subset, not a complete chart.

Optional support is available at **Profile → Support Harsh**: UPI deep link, QR and Copy UPI ID for `pmharsh@fam`. Verify the recipient in your UPI app before paying. HARSH MUSIC never collects a UPI PIN or claims an unverified payment succeeded. [Developer website](https://new-profotilo-flame.vercel.app/).

<a id="build-it-yourself"></a>

## 🛠️ Build it yourself

**Toolchain:** JDK 21 · Android platform `37.0` · Android Build Tools `36.0.0`.

```sh
git clone https://github.com/Dev-Harshupadhyay/HARSH-MUSIC-PLAYER-APK.git
cd HARSH-MUSIC-PLAYER-APK

# Engine-free debug APK, JVM tests and lint
./gradlew --no-daemon -PnativeRuntime=false \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug

# Native runtime variant: provide the documented runtime carrier
./gradlew --no-daemon -PupstreamRuntimeApk=/absolute/path/runtime-carrier.apk \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`. Native-runtime provenance and carrier checksum are documented in the [build workflow](.github/workflows/pr-verification.yml) and [technical / third-party notices](docs/harsh/CREDITS.md). Locally generated debug keys are not interchangeable with a published APK's signing key.

### Project notes

[Implementation v1.10.0](docs/harsh/IMPLEMENTATION-v1.10.0.md) · [Modified files](MODIFIED_FILES.txt) · [Release notes](RELEASE_NOTES_HARSH.md) · [Screenshot gallery](docs/harsh/SCREENSHOTS.md) · [Historical v1.9.1 verification](docs/harsh/VERIFICATION-v1.9.1.md)

## 👨‍💻 Credits

<p align="center">
  <img src="docs/harsh/readme/author.svg" width="100%" alt="HARSH UPADHYAY — HARSH MUSIC branding, UI customization and project maintenance">
</p>

<h3 align="center"><strong>HARSH UPADHYAY</strong></h3>
<p align="center"><strong>HARSH MUSIC branding · UI customization · Project maintenance</strong><br><a href="https://new-profotilo-flame.vercel.app/"><strong>Portfolio / Developer website →</strong></a></p>

## Licence & notices

Licensed under [GPL-3.0](LICENSE). Original copyrights, source attribution and required third-party notices are preserved in the [legal / third-party notices](docs/harsh/CREDITS.md) and corresponding source files.

User-provided reference images are retained without claiming authorship. The approved HARSH MUSIC monogram was generated and selected separately by the user; the README header reuses that approved logo. Technology icons identify their respective tools and trademark owners; they do not imply endorsement. [README image notes](docs/harsh/readme/ASSET-NOTICES.md).
