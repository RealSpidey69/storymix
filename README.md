# Storymix

[Open the hosted app](https://storymix-studio.greatcrest4.chatgpt.site). Storymix drafts an Instagram Story from a photo, a mood, and your favorite artists. It suggests music, captions, and edits you can preview, toggle, and export as a 1080 × 1920 image.

## Phase 2

- Browse live artist results from Apple's iTunes Search API and save up to 30 favorites.
- Guest favorites are saved in the browser. Account favorites sync through ChatGPT Sites and Cloudflare D1 when signed in. Browser favorites from Phase 1 carry over the first time you sync. If the service is unavailable, favorites can still be edited on the device.
- The curated catalog supplies mood-tagged picks. Live tracks broaden coverage and use genre as a rough mood signal, with an explanation in each draft.
- Your photo stays on the device. The service stores saved artist names and catalog IDs. Live search queries go to Apple's US catalog.

## Phase 3

Open **Finish in Instagram** to share or download a 1080 × 1920 JPEG. The system share menu is available when the device supports sharing files. Use **Download Story** whenever you need to add the image from your device. You can include the caption in the image or copy it separately for Instagram.

Copy the title and artist for Instagram’s Music sticker. If the track is unavailable, try another Storymix draft or pick an available track from the same artist in Instagram.

## Installation

On iPhone, use Safari’s **Share → Add to Home Screen**. On Android, use Chrome’s **Install app** or **Add to Home screen**. After the app caches its files, you can draft and export a Story offline using the starter catalog. Catalog searches, sync, and song links need a connection. Add the exported image in Instagram and use the music sticker to find the track.

## Hosted build

Run `node scripts/build.mjs` to bundle the client into a Cloudflare Worker at `dist/server/index.js`. The hosted Worker uses the Sites-provided `oai-authenticated-user-id` header and a D1 database bound as `DB`. There are no Apple API credentials to configure.

## Android preview

Download the signed Android 8.0 or newer APK from [GitHub](https://github.com/RealSpidey69/storymix/blob/android-builds/Storymix.apk). The Java Android shell bundles the Storymix web interface. It uses Android's photo picker, clipboard, file chooser, and share sheet. Drafting and export work offline. Live search uses the hosted catalog API and favorites stay in the app on the device.

Run `android/build.sh` to build an APK. The build uses JDK tooling, Android build-tools 35, and the API 35 platform JAR. Set `ANDROID_BUILD_TOOLS`, `ANDROID_PLATFORM_JAR`, `STORYMIX_KEYSTORE`, `STORYMIX_KEY_ALIAS`, and `STORYMIX_STORE_PASSWORD` in your shell. Keep the signing key private.

## Design

The interface follows [Parchment Atelier](DESIGN.md), adapted to the Story editor. The font files and their licenses are bundled in `dist/fonts` for offline use.
