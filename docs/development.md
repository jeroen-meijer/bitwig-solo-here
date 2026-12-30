# Development

`just test` runs the Java tests with assertions enabled. It needs a JDK (21 or newer) and [just](https://just.systems/). GitHub Actions runs the same tests without Bitwig.

## Build

Install JDK 25 or newer, [uv](https://docs.astral.sh/uv/), jq and Patchbay with its mod kit. Put the JDK's `bin` directory on your path. The build uses Bash and the packaging step uses zip and unzip.

SoloHere uses the class names from Bitwig Studio 6.1.4 for Windows x64. Put your own copy of that build's `bitwig.jar` and `libs.jar` in `bitwig/jars/windows-6.1.4/` or set `BITWIG_JARS` to the directory that holds them. Patchbay maps those names to the version of Bitwig you run.

| Variable | Default |
|---|---|
| `PATCHBAY_DIR` | `~/Applications/Patchbay` |
| `BITWIG` | `/Applications/Bitwig Studio.app` |

Run `just build` to compile the mod into `out/solo-here/`. If you change a hook or access a different non-public Bitwig member, run `just update-manifest` and review the diff in `solo-here/mod.json`. The build checks that the manifest in the repo matches the one in the package.

On macOS, `just check` runs the tests and asks a temporary copy of Patchbay to prepare SoloHere against the installed Bitwig app. It needs a matching map in Patchbay's `maps/` folder. It leaves the running session alone. `just install` runs the same checks and copies the result to `$PATCHBAY_DIR/mods/solo-here`. Restart Bitwig from Patchbay to load the new build.

## Check the controls in Bitwig

1. Loop two tracks. On the first, put two obvious effects after an instrument. Bypass the second effect. Solo the other track.
2. Hold the headphones after the instrument. You should hear the first track without either effect. Release and check that the other track is soloed again.
3. Clear the solo and Shift-hold the same button. Both tracks should play, with the first effect bypassed until you release.
4. Cmd-click after the instrument. Release the mouse. The first track should stay soloed. Cmd-click again to restore both tracks.
5. Option-click there. Both tracks should keep playing without the first effect. Switch to the next device with Option-click. The first effect should return.
6. Stop playback. Check the headphone button, the track solos and both effect switches. The second effect should still be off.

Use Ctrl for Cmd and Alt for Option on Windows and Linux.
