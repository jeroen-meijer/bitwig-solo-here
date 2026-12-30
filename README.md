# SoloHere

Solo a device in Bitwig Studio and hear the chain up to that point. SoloHere adds a headphone button above each device's output meter. Hold it to solo the track and bypass the effects that come after that device. Hold Cmd/Ctrl while clicking to keep the track soloed up to that device. Hold Option/Alt while clicking to keep listening up to that device in the mix without soloing the track. Click again or stop playback to restore the mix.

![SoloHere's headphone button above the output meter between Serum 2 and Thermal](images/solo-here.png)

## Install

1. Download `solo-here-<version>.zip` from [Releases](https://github.com/jeroen-meijer/bitwig-solo-here/releases). Leave it zipped.
2. In [Patchbay](https://github.com/shaboogen-dev/Patchbay), choose **Mods → Add Mod…** and select the ZIP.
3. Tick **Devices: SoloHere** and start Bitwig from Patchbay.

## Build from source

Run `just test` with [just](https://just.systems/) and a JDK (21 or newer). To build the mod, follow the [setup instructions](https://github.com/jeroen-meijer/bitwig-solo-here/blob/main/docs/development.md), then run `just build`. On macOS, `just check` verifies the build with Patchbay and `just install` copies it to your mods folder. Run `just package` to create the ZIP.

[MIT license](https://github.com/jeroen-meijer/bitwig-solo-here/blob/main/LICENSE)
