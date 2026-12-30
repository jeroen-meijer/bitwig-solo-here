# SoloHere

Run `just --list` for the project commands. Run `just test` after changing the controls and `just check` on a Mac with Bitwig and Patchbay. See [development](docs/development.md) for setup and manual checks.

Keep the listening logic in `Audition` and `Gesture` independent of Bitwig. Keep the button hooks in `SoloHere` and access to Bitwig's project and mixer in `DeviceChain`. Check the whole chain before changing any control. Every exit path must restore the mix and remove the listeners.

Keep Bitwig and Patchbay binaries out of Git and release ZIPs. Follow the [release checklist](docs/releasing.md) for packaging.
