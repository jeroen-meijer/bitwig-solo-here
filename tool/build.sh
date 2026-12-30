#!/usr/bin/env bash
set -euo pipefail

kit="$PATCHBAY_DIR/modkit"
api="$kit/bml-api.jar"
modkit="$kit/bml-modkit.jar"
bitwig="$BITWIG_JARS/bitwig.jar"
libs="$BITWIG_JARS/libs.jar"
for file in "$api" "$modkit" "$bitwig" "$libs"; do
    if [[ ! -f "$file" ]]; then
        echo "Missing $file. Check PATCHBAY_DIR and BITWIG_JARS." >&2
        exit 1
    fi
done

out=out/solo-here
rm -rf build/classes "$out"
mkdir -p build/classes "$out"
if [[ ! -f build/compile.jar || "$bitwig" -nt build/compile.jar || "$modkit" -nt build/compile.jar ]]; then
    java -jar "$modkit" compile-jar "$bitwig" build/compile.jar
fi

javac --release "$(jq -er .release solo-here/build.json)" -encoding UTF-8 -proc:none \
    -cp "build/compile.jar:$libs:$api" -d build/classes solo-here/src/jfk/mods/solohere/*.java
java -jar "$modkit" finish build/classes build/hooks.json "$bitwig" "$libs"
jar --create --file "$out/helper.jar" -C build/classes .
uv run --no-project python tool/manifest.py solo-here/mod.json build/hooks.json > "$out/mod.json"
cp -R solo-here/src solo-here/build.json LICENSE README.md "$out/"
mkdir -p "$out/images"
cp images/solo-here.png "$out/images/"
