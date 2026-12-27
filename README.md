# Alfred

<p align="center">
  <img src="assets/brand/logo.png" alt="Alfred emblem — a bat-winged music note" width="180" />
</p>

<p align="center">
  <strong>Music, served properly.</strong><br/>
  A Kotlin Multiplatform music player for Android, desktop, and iOS with synced lyrics, offline playback, and playlist import.
</p>

<p align="center">
  <a href="https://github.com/hacker789official/alfred/actions/workflows/build.yml"><img alt="Build status" src="https://github.com/hacker789official/alfred/actions/workflows/build.yml/badge.svg" /></a>
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue.svg" /></a>
  <a href="https://kotlinlang.org/"><img alt="Kotlin 2.5.0" src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg" /></a>
  <a href="https://developer.android.com/"><img alt="Android min SDK 24" src="https://img.shields.io/badge/Android-API%2024%2B-3DDC84.svg" /></a>
</p>

<p align="center">
  <a href="https://alfred-one-eosin.vercel.app"><strong>alfred-one-eosin.vercel.app</strong></a> — live site with download links to the <a href="https://github.com/hacker789official/alfred/releases/tag/v1.0.0">v1.0.0 GitHub Release</a>
</p>

> **Fresh-start note (December 2026).** Alfred is a clean rebrand of the codebase formerly distributed as Simply Music / Batcave, itself a modified version of [Metrolist](https://github.com/MetrolistGroup/Metrolist). The previous GitHub repository and Vercel deployment were deleted, so this tree — rebranded from `batcave-complete.zip` — is the sole source of truth. Replace every `hacker789official` placeholder after you create the new repository (see [docs/SETUP.md](docs/SETUP.md)).

## Download

| Platform | Artifact | Build command |
| --- | --- | --- |
| Android | `Alfred.apk` (universal, `standard` / `foss` flavors) | `./gradlew :androidApp:assembleStandardRelease` |
| Windows | `Alfred-windows.zip` (portable) + Inno Setup installer | `./gradlew :desktopApp:assembleWindowsRelease` |
| macOS | `Alfred-macos-arm64.dmg` / `Alfred-macos-x64.dmg` | `./gradlew :desktopApp:packageReleaseDmg` |
| Linux | `Alfred-linux-x64.AppImage` | `bash scripts/build_appimage.sh` |
| iOS | `Alfred.app` (simulator) / `Alfred.ipa` (ad hoc) | `bash scripts/build_ios.sh --sim` / `--ipa` |

Binaries are published through **GitHub Releases**. Vercel hosts only the landing page in [`website/`](website/) — it does not build or ship the Android, desktop, or iOS binaries. See [docs/SETUP.md](docs/SETUP.md#what-vercel-hosts-vs-what-github-releases-distributes).

**Problems with Alfred?** Reach out to [arnavrana.dev@gmail.com](mailto:arnavrana.dev@gmail.com) for help with any issue — in the app, open **About → Help & support** to email the same address.

## Features

- **One shared core.** `shared/` holds the Compose Multiplatform UI, playback engine, database, and APIs for every platform. `androidApp/`, `desktopApp/`, and the Swift host in `iosApp/` are thin platform shells.
- **Playback that recovers.** Stream resolution, format/profile fallback, token refresh, and stall recovery are handled in the shared playback layer (`docs/playback.md`). Android plays through Media3/ExoPlayer; desktop decodes through bundled FFmpeg (`shared/src/desktopMain/.../ffmpeg/`).
- **Synced lyrics.** Line-timed lyrics with romanization, translation (including on-device / AI-assisted modes), timing offset, and adjustable size (`docs/romanization.md`, `docs/strings.md`).
- **Offline library.** Downloads, audio cache, playlists, history, and likes live on-device (Room database in `shared/.../db/`; see `docs/audio-cache.md`).
- **Casting and shared listening.** Google Cast / DLNA sessions (`shared/src/jvmSharedMain/.../cast/`), Listen Together over protobuf (`listenTogetherProto/`, `metroproto/`), and Discord Rich Presence.
- **Import and sync.** Playlist import (including Amazon Music import code under `shared/.../amazonmusicimport/`), backup/restore, and optional Last.fm scrobbling (`lastfm.properties`).
- **Localized.** 62 `values-*` resource folders under `shared/src/commonMain/composeResources/` plus Android resources. English is the source language; see `docs/translation-attribution.md` before adding a locale.

## Screenshots

Captured from a local desktop run of Alfred 1.0.1 under a virtual display (Xvfb) as part of the 1.0.1 regression smoke-checks. These verify the Home, Library, History, Statistics, and Listen Together screens load and render correctly; they are not a claim that network playback succeeded in that sandbox.

| Home | Library |
| --- | --- |
| ![Alfred Home with speed dial and content cards](screenshots/desktop-home.png) | ![Alfred Library with playlists, liked, downloaded, and cached sections](screenshots/desktop-library.png) |

| History | Statistics |
| --- | --- |
| ![Alfred History showing the empty-history state](screenshots/desktop-history.png) | ![Alfred Statistics showing the empty-statistics state](screenshots/desktop-statistics.png) |

| Listen Together |
| --- |
| ![Alfred Listen Together showing the not-configured state](screenshots/desktop-listen-together.png) |

## Architecture

```
alfred/
├── shared/            KMP library: commonMain + androidMain + desktopMain + iosMain + skikoMain
│   ├── com.alfred.shared.*   UI, viewmodels, playback, YouTube API, Room DB, cast, lyrics
│   └── composeResources/     strings (62 locales), drawables, files/licenses/
├── androidApp/        Android app (namespace com.alfred.android, applicationId com.alfred.music)
├── desktopApp/        Desktop JVM app (Compose for Desktop / Skiko, mainClass com.alfred.desktop.MainKt)
├── iosApp/            Swift host + AlfredWidget (bundle com.alfred.AlfredApp)
├── opusDecoder/       Android library for Opus decoding (namespace com.alfred.opus)
├── listenTogetherProto/  Protobuf definitions for Listen Together
├── metroproto/        Shared Listen Together protocol definitions
├── alfred-wv2-helper/ .NET WebView2 helper for Windows YouTube login
├── packaging/         release.json, Homebrew, Winget, AUR, Nix, Windows installer templates
├── flatpak/ aur/      Linux desktop integration (app id com.alfred.desktop)
├── website/           Static landing page (Vercel / GitHub Pages)
├── screenshots/       Desktop smoke-check screenshots used in this README
├── scripts/           Build, packaging, icon, and check scripts (+ Python tests)
└── docs/              Developer documentation — start with docs/development.md
```

Kotlin targets in `shared` are `androidTarget`, `jvm("desktop")`, `iosArm64()`, and `iosSimulatorArm64()`, with shared `jvmSharedMain` / `skikoMain` source sets. Versions are pinned in `gradle/libs.versions.toml` (Kotlin 2.5.0, Compose Multiplatform 1.13.0, Media3 1.12.0-rc02, Android Gradle Plugin 9.5.3, NDK 30.0.16248370) and the Gradle wrapper is 9.9.4. The app version lives in `gradle.properties` as `appVersion` (currently `1.0.1`).

## Quick start

### Prerequisites

- **JDK 25** (Temurin 25.0.5.1 or newer). The root build enforces Java 25 exactly:
  `require(Runtime.version().feature() == 25 …)`. Older JDKs fail configuration on purpose.
- **Android:** SDK Platform 37.2 (per `docs/development.md`), NDK `30.0.16248370`, CMake `4.1.2`. On Linux/macOS, `./scripts/deps.sh` provisions Temurin 25 and the Android SDK; it refuses Windows — install manually there.
- **Desktop (Linux):** system WebKitGTK libraries for the embedded login views.
- **iOS:** macOS with Xcode 27.1+ and an installed iOS Simulator runtime. iOS targets cannot be built on Linux.

### Run and build

```bash
# Desktop (fastest path to a running app)
./gradlew :desktopApp:run
./gradlew :desktopApp:build

# Android debug APK, then install
./gradlew :androidApp:assembleStandardDebug
adb install -r androidApp/build/outputs/apk/standard/debug/androidApp-standard-debug.apk

# iOS simulator (macOS only)
./scripts/build_ios.sh --sim --run
```

The `Makefile` wraps the common commands: `make build`, `make run`, `make android-debug`, `make android-release`, `make dist`, `make test`, `make lint`, `make flatpak-build`, `make build-appimage`. Run `make help` for the full list.

### Test and lint

```bash
./gradlew test                                        # all unit tests (Makefile: make test)
./gradlew :shared:desktopTest :desktopApp:jvmTest     # desktop + shared (make test-desktop)
./gradlew :androidApp:testStandardDebugUnitTest :shared:testAndroidHostTest
./gradlew :shared:iosSimulatorArm64Test               # macOS only
./gradlew ktlintCheck                                 # make lint  (make format to auto-fix)
```

Per-platform check recipes are in [`docs/checks.md`](docs/checks.md). Live YouTube tests are opt-in and never run in CI.

## Troubleshooting

- **`Java 25.0.5.1 or a newer Java 25 update is required`** — your `JAVA_HOME` is not Temurin 25. Run `./scripts/deps.sh` (Linux/macOS) or install Temurin 25 and point `JAVA_HOME` at it, then retry with `./gradlew --stop` first.
- **Desktop FFmpeg errors in CI** — desktop jobs must build FFmpeg before Gradle and set `SIMPLYMUSIC_FFMPEG_JAR` → now `ALFRED_FFMPEG_JAR`. Local desktop runs use the bundled FFmpeg natives; see `docs/desktop.md`.
- **Android SDK / NDK missing** — install Platform 37.2, NDK `30.0.16248370`, and CMake `4.1.2`; accept licenses and set `sdk.dir` in the untracked `local.properties`. CI does this with `sdkmanager` in `.github/workflows/build.yml`.
- **iOS build on Linux** — unsupported by design (`kotlin.native.enableKlibsCrossCompilation=false`). Use macOS + Xcode, or compile-check shared iOS sources only.
- **WebView2 missing (Windows)** — install or repair the Microsoft Edge WebView2 Runtime. Login falls back to token login; see `docs/desktop.md`.
- **Stale `packaging/release.json` hashes** — the file was rebranded for Alfred but its `sha256` values still describe the pre-rebrand 14.2.0 artifacts. Regenerate them at the first Alfred release; the `_note` field in the file says the same.

## Documentation

Start with [`docs/development.md`](docs/development.md) for setup, then [`docs/SETUP.md`](docs/SETUP.md) for the fresh GitHub/Vercel/release setup. Deeper topics: [`docs/playback.md`](docs/playback.md), [`docs/desktop.md`](docs/desktop.md), [`docs/innertube.md`](docs/innertube.md), [`docs/listen-together.md`](docs/listen-together.md), [`docs/releasing.md`](docs/releasing.md), [`docs/distribution.md`](docs/distribution.md), [`docs/checks.md`](docs/checks.md). The visual identity is documented in [`branding/BRAND.md`](branding/BRAND.md).

## Credits, license, and third-party notices

Alfred is a modified version of [Metrolist](https://github.com/MetrolistGroup/Metrolist), copyright its original authors, rebranded and modified in December 2026 (see [`NOTICE.md`](NOTICE.md)). It is distributed under the **GNU General Public License v3.0** — see [`LICENSE`](LICENSE). The GPL requires the credit in `NOTICE.md` and the `LICENSE` file to stay with every copy you share.

Third-party license texts under `shared/src/commonMain/composeResources/files/licenses/` (GlyphMind, Google Sans Flex, OpenScreen) are bundled with the app and must be kept intact. Upstream InnerTune/Metrolist string resources keep their attribution comments in `values/strings.xml`. Alfred hosts no music and is not affiliated with Google or YouTube.

## Repository setup

To publish Alfred from scratch — new GitHub repo, first release, and Vercel landing page — follow [`docs/SETUP.md`](docs/SETUP.md). In short: create an empty `alfred` repository, push this tree as `main`, set the `KEYSTORE_*` secrets if you want signed Android releases, tag `v<appVersion>`, and point Vercel at `website/`.
