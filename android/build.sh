#!/usr/bin/env bash
set -euo pipefail

: "${ANDROID_BUILD_TOOLS:?Set ANDROID_BUILD_TOOLS to Android build-tools 35 or newer}"
: "${ANDROID_PLATFORM_JAR:?Set ANDROID_PLATFORM_JAR to the API 35 android.jar}"
: "${STORYMIX_KEYSTORE:?Set STORYMIX_KEYSTORE to the signing keystore path}"
: "${STORYMIX_STORE_PASSWORD:?Export STORYMIX_STORE_PASSWORD for signing}"
: "${STORYMIX_KEY_ALIAS:?Set STORYMIX_KEY_ALIAS to the signing key alias}"

root=$(cd "$(dirname "$0")/.." && pwd)
output=${1:-"$root/android/out/Storymix.apk"}
build=$(mktemp -d)
trap 'rm -rf "$build"' EXIT
mkdir -p "$build/classes" "$build/dex" "$build/assets" "$(dirname "$output")"
cp "$root/dist/demo.jpg" "$build/assets/"
(
  cd "$root"
  node --input-type=module -e 'import {tracks,moods} from "./dist/catalog.mjs"; console.log(JSON.stringify({tracks,moods}));'
) > "$build/assets/catalog.json"
"$ANDROID_BUILD_TOOLS/aapt2" compile --dir "$root/android/res" -o "$build/resources.zip"
"$ANDROID_BUILD_TOOLS/aapt2" link --manifest "$root/android/AndroidManifest.xml" \
  -I "$ANDROID_PLATFORM_JAR" -A "$build/assets" -o "$build/unsigned.apk" "$build/resources.zip"
if [[ -n "${ECJ_JAR:-}" ]]; then
  compiler=(java -jar "$ECJ_JAR" -warn:-deprecation)
else
  compiler=(javac)
fi
"${compiler[@]}" -source 8 -target 8 -classpath "$ANDROID_PLATFORM_JAR" -d "$build/classes" \
  "$root"/android/src/dev/storymix/app/*.java
find "$build/classes" -name '*.class' -print0 | xargs -0 "$ANDROID_BUILD_TOOLS/d8" \
  --release --min-api 26 --lib "$ANDROID_PLATFORM_JAR" --output "$build/dex"
(cd "$build/dex" && zip -q "$build/unsigned.apk" classes.dex)
"$ANDROID_BUILD_TOOLS/zipalign" -f 4 "$build/unsigned.apk" "$build/aligned.apk"
"$ANDROID_BUILD_TOOLS/apksigner" sign --ks "$STORYMIX_KEYSTORE" --ks-key-alias "$STORYMIX_KEY_ALIAS" \
  --ks-pass env:STORYMIX_STORE_PASSWORD --out "$output" "$build/aligned.apk"
"$ANDROID_BUILD_TOOLS/apksigner" verify --verbose "$output"
