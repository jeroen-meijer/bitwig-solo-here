# SoloHere

Solo a device in Bitwig Studio and hear the chain up to that point. SoloHere adds a headphone button above each device's output meter. Hold it to solo the track and bypass the effects that come after that device. Release it to hear the full mix again.

Say you've got **Serum 2 → Thermal → Rift**. Hold the headphones after Serum 2 to hear the synth without either effect. Move to Thermal to hear what the distortion adds. At Rift you hear the whole chain.

## Install

1. Download `solo-here-<version>.zip` from [Releases](https://github.com/jeroen-meijer/bitwig-solo-here/releases). Leave it zipped.
2. In [Patchbay](https://github.com/shaboogen-dev/Patchbay), choose **Mods → Add Mod…** and select the ZIP.
3. Tick **Devices: SoloHere** and start Bitwig from Patchbay.

## Controls

| What you want to hear | While you hold the button | Until you click again |
|---|---|---|
| Just this track up to the device | Hold | Cmd-click (Ctrl-click on Windows or Linux) |
| The same change in the mix, with your existing solos | Shift-hold | Option-click (Alt-click on Windows or Linux) |

Click the same button again or stop playback to restore the mix. Click another device's headphones to switch listening points. If you have only one track playing, both modes can sound identical. Check the track's **S** button to see whether SoloHere has soloed it.

## What stays in the signal path?

The track fader, sends, returns, group effects and master effects stay in place. Your master limiter still works. A limiter later on the same track gets bypassed, so watch the level. Switching effects can cut off reverb and delay tails.

SoloHere changes what the audio engine plays. The saved device switches stay where you left them. End the audition before bouncing or exporting.

The headphones appear on instruments and audio effects in a track's main chain. Nested chains and the master have no button. SoloHere skips an audition if arranger recording or automation write is on, or if a later device's **On** switch has automation. With **Solo as Cue** on, use Shift or Option to listen in the mix.

## Build from source

Run `just test` with [just](https://just.systems/) and a JDK (21 or newer). To build the mod, follow the [setup instructions](https://github.com/jeroen-meijer/bitwig-solo-here/blob/main/docs/development.md), then run `just build`. On macOS, `just check` verifies the build with Patchbay and `just install` copies it to your mods folder. Run `just package` to create the ZIP.

[MIT license](https://github.com/jeroen-meijer/bitwig-solo-here/blob/main/LICENSE)
