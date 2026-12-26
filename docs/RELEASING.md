# Releasing Sonora

Notes for the maintainer. To build Sonora for yourself, the Build section of the README is all you
need.

## Version

The version name and code live in `gradle/libs.versions.toml` as `version-name` and
`version-code`. Raise both before tagging. Android refuses to install an update whose version code
is not higher than the installed one.

## Signing

Gradle signs release builds itself when these environment variables are set:

| Variable | Holds |
|---|---|
| `KEYSTORE_FILE` | Location of the release keystore |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias |
| `KEY_PASSWORD` | Key password |

Without them, `./gradlew :app:assembleRelease` still builds, but the APKs are unsigned and will not
install. Release APKs are written to `app/build/outputs/apk/release/`, one per ABI.

`build-and-sign-apk.sh` is the other way to produce a signed APK locally. It reads its own set of
variables, which `./build-and-sign-apk.sh --help` lists. Keep the keystore and its passwords out of
the repository.

## CI

- `ci.yml` runs on pull requests to `main`. It runs the unit tests and builds a debug APK, and it
  skips changes that only touch the README or `docs/`.
- `release.yml` runs when a `v*` tag is pushed. It decodes the keystore from the repository's
  secrets, builds a signed release, and publishes only the 64-bit ARM APK as
  `sonora-<version>.apk` on a new GitHub release.

To release, merge to `main`, then push a tag such as `v1.2.7`.

## README images

The banner, the nine panels and the download button are HTML pages in `docs/readme/source`, exported
with headless Chrome.

1. Replace a screenshot in `docs/readme/source/shots/`. Use a real capture from the latest build,
   with the status bar cropped off and no personal account details on screen.
2. Run `node docs/readme/source/export.js` to render every image into `docs/readme/source/out/`.
3. Run `powershell -File docs/readme/source/compress.ps1` to write the compressed copies into
   `docs/readme/`, which is where the README reads them from.

`social-preview.png` is the image to upload in the repository settings under Social preview.
