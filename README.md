# Storymix

Storymix helps you draft an Instagram Story from a photo, a mood, and your favorite artists. It suggests three song and caption pairings and photo edits you can preview, toggle, and export as a 1080 × 1920 image.

## Run locally

Start a static server from the repository root.

```sh
python3 -m http.server 3000 --directory dist
```

Open http://localhost:3000. There are no packages to install.

## Install on your phone

Serve the `dist` directory over HTTPS. Open Storymix in Safari on iPhone and use **Share → Add to Home Screen**, or use **Install app** or **Add to Home screen** in Chrome on Android. After the app caches its files, drafting and export work offline. Song links require a connection.

Photos are processed locally. The app saves artist preferences in your browser and uses a curated song catalog. To finish a Story, add the exported image in Instagram and find the track in the music sticker.
