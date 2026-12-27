# Alfred 1.0.0

First release under the Alfred name: a clean-slate rebrand of the Simply Music / Batcave codebase (itself derived from Metrolist), with a new visual identity built around the bat-winged music-note emblem.

## Highlights

- **New identity:** Alfred master logo across Android adaptive icons, desktop (`.ico`/`.icns`), iOS, Flatpak, and the website. See `branding/BRAND.md`.
- **Same engine, new name:** Kotlin Multiplatform core (Kotlin 2.5.0, Compose Multiplatform 1.13.0) for Android, Windows, macOS, Linux, and iOS; Media3 on Android, bundled FFmpeg on desktop.
- **Synced lyrics** with romanization and translation, offline downloads and cache, playlist import, casting (Google Cast / DLNA), Listen Together, Discord Rich Presence, and backup/restore.

## Downloads

- Android: `Alfred.apk`
- Windows: `Alfred-windows.zip` (portable) and `Alfred-Setup-windows-x64.exe` (installer)
- macOS: `Alfred-macos-arm64.dmg`, `Alfred-macos-x64.dmg`
- Linux: `Alfred-linux-x64.AppImage`
- Verify with `SHA256SUMS`.

## Upgrade notes

Alfred uses new identifiers (`com.alfred.music` on Android, `com.alfred.AlfredApp` on iOS, `com.alfred.desktop` on desktop/Linux), so it installs alongside — not over — Simply Music/Batcave builds. Export a backup from the old app and restore it in Alfred if you want your library. GPL-3.0; see `LICENSE` and `NOTICE.md`.
