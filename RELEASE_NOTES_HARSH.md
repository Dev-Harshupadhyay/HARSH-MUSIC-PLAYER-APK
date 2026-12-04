# HARSH MUSIC · Personal Welcome & Discovery

## New in v1.7.2 / harsh.3

- A premium welcome popup after the animated launch screen, with **Don't show again** and **Get started**. The checkbox is stored on the phone; About can re-enable it for a future fresh launch.
- Explicit **English | हिन्दी** chips: each button selects its own language and highlights the active choice. The selection is remembered for HARSH MUSIC's welcome, setup, discovery and About text.
- Skippable first-run music-language, favourite-artist and mood setup; editable through **Settings → Music preferences**.
- Home shows live preference-seeded YouTube Music results. Existing playlists, pins, downloads, local files, lyrics and playback code remain in place.
- Recent-release metadata from the **Apple iTunes India catalogue**, filtered to real dated entries within the last 90 days and sorted newest first. This is a catalogue subset, not an exhaustive/global latest-song chart. Empty/offline/service-error states are honest.
- Tapping release metadata finds existing YouTube Music recordings; the user chooses a result. Metadata is never passed to playback as a fabricated URI.
- **Settings → About HARSH MUSIC** introduces Harsh Upadhyay, explains the app and retains upstream/service attribution.

## Build and installation

ARM64 Android 8.0+. This is a signed debug-variant APK, published only after assembly, unit tests, lint and signature verification succeed. The original native Spotify runtime remains included unchanged from the checksum-verified upstream v1.7.1 carrier.

**Important:** debug signing certificates from different GitHub runner builds may differ. If Android reports a signature conflict with your previous installation, export a backup before replacing it. Uninstalling deletes app-private data/downloads. This APK is not represented as a seamless, same-certificate production update.

## Privacy and scope

Optional music preferences are saved locally. Selected music-language/artist/mood terms are used in YouTube Music and Apple iTunes discovery queries. No name/email is required, and this feature does not upload listening history. Existing account/provider requirements still apply.

Original app copyright, GPL-3.0 license and third-party service notices remain intact. This customization does not claim authorship of the original Spotifeur app or its engines. Physical-device streaming/account testing is not implied by a successful build.
