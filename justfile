set shell := ["bash", "-eu", "-o", "pipefail", "-c"]

export PATCHBAY_DIR := env("PATCHBAY_DIR", home_directory() / "Applications/Patchbay")
export BITWIG := env("BITWIG", "/Applications/Bitwig Studio.app")
export BITWIG_JARS := env("BITWIG_JARS", "bitwig/jars/windows-6.1.4")
source := "solo-here/src/jfk/mods/solohere"

default:
    @just --list

# Test the controls and mix restoration without Bitwig.
test:
    mkdir -p build/tests
    javac --release 21 -d build/tests {{source}}/{Audition,Gesture}.java tests/AuditionTest.java
    java -ea -cp build/tests jfk.mods.solohere.AuditionTest

[private]
compile:
    bash tool/build.sh

# Refresh the hook metadata after changing a hook or access to a Bitwig member.
update-manifest: compile
    cp out/solo-here/mod.json solo-here/mod.json

build: compile
    diff -u solo-here/mod.json out/solo-here/mod.json

# Ask Patchbay to prepare the mod in a temporary directory on macOS.
check: test build
    bash tool/prepare.sh

install: check
    ditto out/solo-here "$PATCHBAY_DIR/mods/solo-here"

package: build
    #!/usr/bin/env bash
    set -euo pipefail
    cd out
    archive=$(jq -er '.mod | .id + "-" + .version + ".zip"' solo-here/mod.json)
    rm -f -- "$archive"
    COPYFILE_DISABLE=1 zip -Xqr "$archive" solo-here -x '*/.DS_Store'
    unzip -tq "$archive"
