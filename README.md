<p align="center">
    <picture>
        <source media="(prefers-color-scheme: dark)" srcset="art/banner-dark.svg">
        <source media="(prefers-color-scheme: light)" srcset="art/banner-light.svg">
        <img src="art/banner-light.svg" alt="Pulse Circuit, an animated geometric screensaver with no tracking or analytics" width="800">
    </picture>
</p>

<p align="center">A moving three-dimensional circuit with shaded hardware and traveling light for Fire TV and Android TV.</p>

<p align="center"><strong><a href="https://github.com/jeremykenedy/fire-tv-toolkit#desktop-app">Install with Fire TV Toolkit</a></strong><br>Download Toolkit for macOS, Windows or Linux, connect your TV and open <a href="https://github.com/jeremykenedy/fire-tv-toolkit/blob/main/docs/DESKTOP.md#install-all-screensavers">Screensavers</a>.</p>

<p align="center">
    <a href="https://github.com/jeremykenedy/pulse-circuit/releases"><img src="https://img.shields.io/github/downloads/jeremykenedy/pulse-circuit/total?label=downloads" alt="GitHub release downloads"></a>
    <a href="https://github.com/jeremykenedy/pulse-circuit/releases"><img src="https://img.shields.io/github/v/release/jeremykenedy/pulse-circuit?label=latest%20release" alt="Latest stable release"></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="Apache License 2.0"></a>
    <a href="https://github.com/jeremykenedy"><img src="https://img.shields.io/github/followers/jeremykenedy?label=Follow&style=social" alt="Follow jeremykenedy on GitHub"></a>
    <a href="https://github.com/jeremykenedy/pulse-circuit"><img src="https://img.shields.io/badge/Star-this%20repo-yellow?logo=github&style=social" alt="Star this repository"></a>
    <a href="https://github.com/sponsors/jeremykenedy"><img src="https://img.shields.io/badge/Sponsor-jeremykenedy-ea4aaa?logo=githubsponsors&logoColor=white" alt="Sponsor jeremykenedy"></a>
</p>

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Fire TV Toolkit](#fire-tv-toolkit)
- [Configuration](#configuration)
- [Privacy](#privacy)
- [Screenshots](#screenshots)
- [Device verification](#device-verification)
- [Build and test](#build-and-test)
- [Documentation](#documentation)
- [Support](#support)
- [License](#license)

## Overview

Pulse Circuit moves across a detailed circuit board with raised components, fine metallic connections and traveling light. Choose the camera, component geometry, density, colors and lighting in the app.

Show some love by starring this repository on GitHub.

## Features

| Feature | What it does | Guide |
| --- | --- | --- |
| Live GPU scene | Shaded three-dimensional hardware with moving circuit light. | [Architecture](docs/ARCHITECTURE.md) |
| Scene controls | Choose colors, density, motion, depth, camera, glow and trails. | [Configuration](docs/CONFIGURATION.md) |
| Performance controls | Set rendering detail and a 24, 30 or 60 fps cap. | [Configuration](docs/CONFIGURATION.md#rendering-controls) |
| Saved preferences | Keep local choices through an in-place upgrade. | [Installation](docs/INSTALLATION.md) |
| Host settings | Read supported options and update visual preferences. | [Settings contract](docs/CONFIGURATION.md) |


## Requirements

- Fire TV, Android TV, or Google TV based on Android API 23 or later. The device must expose Android DreamService selection to install and activate third-party screensavers.
- For ADB installation, Android platform tools and an authorized TV connection.
- For building, Android SDK platform 36, build-tools 36.0.0, Java, OpenSSL, `keytool`, and `zip`.

OpenGL ES 2.0 is required. Rendering detail controls the surface width, up to 1920 pixels. Native 4K output and physical Fire TV frame rates remain unverified for 1.1.0.

## Installation

Connect to the TV and run the guided installer. It downloads the latest signed APK and matching checksum from this repository's GitHub release, verifies the checksum, then asks ADB to install or update the app.

```bash
adb connect TV_IP:5555
python3 install.py --serial TV_IP:5555
```

Open Pulse Circuit from the TV launcher to preview the animation and change its settings. Then choose Pulse Circuit in the device's screensaver or ambient display settings. The installer does not silently change the active screensaver, timeouts, power settings, or OS update settings.

To install a local build, run `bash build.sh` and pass `--apk build/pulse-circuit.apk`. To remove the app, run `python3 install.py --serial TV_IP:5555 --uninstall` and confirm the removal prompt. See the [installation guide](docs/INSTALLATION.md) for unattended flags and details.

## Fire TV Toolkit

[Fire TV Toolkit](https://github.com/jeremykenedy/fire-tv-toolkit) can install, select, update, and remove Pulse Circuit alongside its other screensavers. It also manages screensaver and sleep timers and can protect supported settings from reversion on Fire TV.

```bash
git clone https://github.com/jeremykenedy/fire-tv-toolkit.git
cd fire-tv-toolkit
node setup.js
```

From the Toolkit CLI, install or update this saver, select it, or remove it:

```bash
firetv-screensavers --install=pulse-circuit --yes
screensaver --set=pulse-circuit
firetv-screensavers --uninstall=pulse-circuit --yes --force
```

Run `firetv-screensavers --help` for the current Toolkit options. These commands install and select the app; the app's palette and animation options remain in Pulse Circuit settings.

[Fire TV UI](https://github.com/jeremykenedy/fire-tv-ui) can select Pulse Circuit and show its preview after the saver is installed. Its Screensavers menu can install and preview catalogued savers.

## Configuration

Open Pulse Circuit from the TV launcher. Changes are stored locally and applied when the next screensaver session starts.

| Setting | Options | Default |
|---|---|---|
| Arena | Midnight, Violet, Ember, Random | Midnight |
| Shape density | A few, A handful, Many, A ton, Schools, Random | Many |
| Geometry | Mixed polygons, Triangles, Diamonds, Hexagons, Random | Mixed polygons |
| Motion speed | Slow, Steady, Fast, Random | Steady |
| Neon palette | Cyan and blue, Magenta and violet, Lime and aqua, Amber and coral, Random | Cyan and blue |
| Pulse rhythm | Calm, Balanced, Rapid, Random | Balanced |
| Light intensity | Dim, Balanced, Bright, Random | Bright |
| Randomize all | Off or on, choosing new values at each start | Off |

The exported provider exposes this schema and saved values for compatible host apps. See [configuration](docs/CONFIGURATION.md) for the provider contract.

## Privacy

Pulse Circuit has no ads, analytics, telemetry, crash reporting, tracking, or runtime network access. Its manifest requests no network permission and the app makes no network requests. The optional installer contacts GitHub only after you run it, to download the release APK and checksum. It does not upload device or usage data. GitHub may receive ordinary request metadata for that download.

## Screenshots

Pulse Circuit 1.1.0 on a Google TV API 34 emulator. The two preview frames show continuing camera and circuit motion. See [verification](docs/VERIFICATION.md) for the limits of these checks.

<table><tr>
<td><img src="art/screenshots/preview-v1.1.0-api34.png" alt="Pulse Circuit shaded three-dimensional components and illuminated circuit traces"></td>
<td><img src="art/screenshots/later-v1.1.0-api34.png" alt="A later frame with the camera and moving light at a different position"></td>
<td><img src="art/screenshots/settings-v1.1.0-api34.png" alt="Pulse Circuit 1.1.0 native settings"></td>
</tr></table>

## Device verification

Android TV emulator coverage and physical device coverage are recorded separately. No physical Fire TV, Android TV, or Google TV model is claimed as tested unless listed in the [verification matrix](docs/VERIFICATION.md). If you own an untested device, please test installation, DreamService selection, remote navigation, animation, pause/resume, and removal, then report the model, OS/API, resolution, and results in the issue tracker.

## Build and test

```bash
bash test.sh
bash scripts/test-python-coverage.sh
bash scripts/test-coverage.sh
bash scripts/check-style.sh
python3 scripts/check-docs.py
python3 scripts/check-privacy.py
bash build.sh
```

The Java option-resolution tests and installer tests cover app-owned logic. The coverage scripts enforce 100% line and branch coverage for those testable units. Android framework classes and the drawing surface are outside host-side coverage; runtime behavior still requires emulator or device testing. See [testing](docs/TESTING.md) and [building](docs/BUILDING.md).

## Documentation

- [Building](docs/BUILDING.md)
- [Installation](docs/INSTALLATION.md)
- [Configuration and settings provider](docs/CONFIGURATION.md)
- [Architecture and rendering](docs/ARCHITECTURE.md)
- [Testing and coverage](docs/TESTING.md)
- [Device verification](docs/VERIFICATION.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)
- [Release process](docs/RELEASING.md)
- [Version 1.1.0](docs/releases/v1.1.0.md)
- [Release notes](docs/releases/)

## Support

Use the [issue tracker](https://github.com/jeremykenedy/pulse-circuit/issues) for bugs and feature requests. Please include the TV model, OS/API level, display resolution, and reproduction steps when reporting a device issue.

## License

Pulse Circuit is licensed under the [Apache License, Version 2.0](LICENSE). See [NOTICE](NOTICE) for project notices.
