# Releasing SoloHere

1. Set a new version in `solo-here/mod.json`. Run `just check` and `just package`.
2. Install the ZIP from `out/` through Patchbay and [check the controls](development.md#check-the-controls-in-bitwig). Record the Bitwig version, Patchbay version and platform in the release notes.
3. Move the entries under `## Upcoming` in `CHANGELOG.md` to a dated version heading. Commit the changes and tag that commit with `v<version>`.
4. Attach `solo-here-<version>.zip` to the GitHub release. Keep the filename and version in sync with the manifest. Use a new version for each published build.

## Where to list a public release

- [Patchbay Launcher](https://github.com/arius77R/patchbay-launcher/blob/main/docs/PUBLISHING.md) finds public repositories with the `patchbay-mod` topic. It reads `solo-here/mod.json` on the default branch and downloads the ZIP from a published release. To request a recommendation, open an issue or pull request on [bitwig-mods-list](https://github.com/arius77R/bitwig-mods-list).
- Submit the GitHub link to [Bitmod](https://bitmod.app). The [catalog maintainer](https://www.reddit.com/r/Bitwig/comments/1yazh7p/bitmod_a_catalog_for_patchbay_mods/) requires public source code and reviews submissions after the release files pass automated checks.
- Find the latest [Weekly Mods & Patchbay Showcase](https://www.reddit.com/r/Bitwig/search/?q=Weekly%20Mods%20Patchbay%20Showcase&restrict_sr=1&sort=new) on r/Bitwig. Post a top-level comment with the project link, what the mod does and the versions you tested. A short clip switching between the synth and the first effect makes the difference easy to hear.
