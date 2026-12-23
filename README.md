# OpenSCore

OpenSCore is a free, open-source Android app for controlling Soundcore earbuds and headphones, with a UI inspired by the official Soundcore app.

**OpenSCore is not affiliated with, endorsed by, or sponsored by Soundcore or Anker Innovations.** "Soundcore" is a trademark of its respective owner and is used here only to describe device compatibility. See [Legal](#legal) below.

## Features

- Soundcore-style device home with battery, equalizer, controls and quick toggles
- Equalizer presets with gradient preset cards and a live EQ curve
- Per-earbud tap control configuration
- Works with the same devices as the upstream project

## Screenshots

| Onboarding | Devices | Device home |
| --- | --- | --- |
| <img src="screenshots/android/01-onboarding.png" width="220"> | <img src="screenshots/android/02-devices.png" width="220"> | <img src="screenshots/android/03-home.png" width="220"> |

| Equalizer | Controls | Action picker |
| --- | --- | --- |
| <img src="screenshots/android/04-equalizer.png" width="220"> | <img src="screenshots/android/05-controls.png" width="220"> | <img src="screenshots/android/06-action-picker.png" width="220"> |

## Install

Download the APK from the [latest GitHub release](https://github.com/openscore-project/OpenSCore/releases/latest) (arm64-v8a) and install it directly.

### Obtainium

OpenSCore can be installed and updated through [Obtainium](https://github.com/ImranR98/Obtainium) using the GitHub source — no F-Droid needed:

1. In Obtainium, tap **Add App**.
2. Choose **GitHub** as the source and paste `https://github.com/openscore-project/OpenSCore`.
3. Obtainium will offer the latest release APK (arm64-v8a). Future releases update in place; the release APK is signed with a stable project key, so updates install cleanly.

## Supported devices

OpenSCore inherits device support from [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30#supported-devices). That list includes dozens of Soundcore headphones, earbuds and speakers - for example the R50i / P20i / P25i (A3949), Space A40, Liberty 4 NC and Life Q30.

## A hard fork of OpenSCQ30

OpenSCore is a **hard fork** of [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30) by Kyle Scheuing and the OpenSCQ30 contributors.

We did not start from scratch. We are reusing OpenSCQ30's Rust protocol core, its device support, and its Android infrastructure, and we intend to keep pulling in their device support and protocol work as it lands upstream. The main thing we are changing is the presentation: OpenSCore aims to look and feel much more like the Soundcore app.

Huge thanks to everyone who reverse-engineered these devices and wrote the original implementation. If you find a protocol bug, it is very likely their work, not ours - and if you like the engine, go star their project.

Upstream project: <https://github.com/Oppzippy/OpenSCQ30>

We also tip our hat to [Gadgetbridge](https://codeberg.org/Freeyourgadget/Gadgetbridge), which has been proving for years that vendor gadgets can be used without vendor apps.

## Building

You need Rust, a JDK, the Android SDK and NDK, and `cargo-ndk`.

```sh
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android i686-linux-android
cargo install cargo-ndk
```

Create `android/local.properties` with your SDK path, then:

```sh
cd android
./gradlew assembleArm64-v8aDebug
```

The APK is written to `android/app/build/outputs/apk/arm64-v8a/debug/`.

## License

OpenSCore is licensed under the **GNU General Public License, version 3 or later**. See [LICENSE.txt](LICENSE.txt).

Because OpenSCore is derived from OpenSCQ30, the code remains under the GPL and any distributed build must remain open source under the same terms. You cannot use this codebase to ship a closed-source app.

The OpenSCore name, logo and original UI design are © 2026 the OpenSCore contributors. The Soundcore-inspired layout is our own interpretation, not a copy of Soundcore's assets. All device names and trademarks belong to their respective owners.

## Legal

- OpenSCore is an independent, community project. It is **not** an official Soundcore app and has no connection to Anker Innovations.
- "Soundcore" and device names are trademarks used only to describe what the software interoperates with.
- The app controls your earbuds over Bluetooth using the protocol implementation inherited from OpenSCQ30. It does not contain Soundcore's proprietary code or assets.
- Changing settings and firmware state on your device is at your own risk.

This project is not legal advice. If you plan to publish it commercially, talk to a lawyer - especially about trademarks and the GPL.
