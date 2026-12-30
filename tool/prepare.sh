#!/usr/bin/env bash
set -euo pipefail

scratch=$(mktemp -d)
trap 'rm -rf "$scratch"' EXIT
mkdir -p "$scratch"/{loader,config,mods,maps}
touch "$scratch/config/portable"
for item in app api jvmti tools platform.sh prepare-mod.sh; do
    cp -R "$PATCHBAY_DIR/loader/$item" "$scratch/loader/"
done
version=$(/usr/libexec/PlistBuddy -c 'Print :CFBundleShortVersionString' "$BITWIG/Contents/Info.plist")
cp -R "$PATCHBAY_DIR/maps/macos-$version-map1" "$scratch/maps/"
cp -R out/solo-here "$scratch/mods/"
sh "$scratch/loader/prepare-mod.sh" "$BITWIG/Contents/Java" "$scratch/mods"
