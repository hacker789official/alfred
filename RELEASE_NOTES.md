# Alfred 1.0.9

- Alfred tools: playlist import by link, mixes, duplicate remover, streaks, stats and recap.
- Artist pages: add the top songs to your library as a playlist.
- New Founder perks: badge symbols, gradient name, eight colours, numbered badges and a supporter card.

# Alfred 1.0.8

- Downloads: fewer at once, and dead network connections are dropped.
- Windows: deleting a download that is in use no longer fails.

# Alfred 1.0.7

- Fixed a crash ("about to crash") around downloads and menus.

# Alfred 1.0.6

- Your name with your badge under it, and more Founder exclusives.
- Guided tour that highlights each control.
- Customize screen: live preview, themes, badge and accent style.
- Download limits: Free 20, Plus 200, Founder unlimited.
- New version popup with progress, or ignore until next launch.

# Alfred 1.0.5

- Family plans, copyable payment claim and 2-year keys.
- Gold Support button in the app and on the website.
- Individual, Duo and Family plans.
- Help and support page in the welcome tour, and a website guide.
- Website: direct downloads and download counts.

# Alfred 1.0.4

- Support screen: five new themes that unlock with a licence key, planned perks and creator link.

# Alfred 1.0.3

- New: Support Alfred button on the About screen, with UPI support and a preview of upcoming plans.

# Alfred 1.0.2

- Playback: newer InnerTubeX, which retries requests YouTube refuses.
- Windows sign-in: account lookup now stops after 45 seconds and shows an error instead of loading forever.
- Windows installer: replaces the previous version and removes the earlier Batcave build.

# Alfred 1.0.1

Patch release fixing the playback/download stalls, wrong in-app logo, Listen Together connection error, and failed CI runs reported against 1.0.0.

## What was fixed

- **Downloads no longer freeze mid-track** (e.g. stuck at ~23%): SABR audio collection now fails after 30s with no chunk instead of waiting forever, each download attempt (resolve + transfer) is bounded to 5 minutes and retried with a refreshed stream URL, and FFmpeg stream-copy/transcode steps are time-bounded. Failures are now written to the app log (`AppLogger`) instead of silent `println`s, so a failed download shows a real error and can be retried.
- **History and Statistics no longer spin forever:** local history reads time out after 20s, the YouTube history sync after 30s, and the Last.fm enrichment fetch after 15s (local statistics still show if Last.fm is slow). Timeouts are logged and shown as load errors instead of an endless spinner.
- **Correct Alfred logo everywhere in the app:** the top-left title icon and the desktop window/taskbar/Dock icon previously drew an old generic white vector glyph (`logo_foreground`) tinted with the theme color — that is why the in-app logo looked different from the packaged app icon. They now draw the real bat-winged Alfred mark (`logo.png`, untinted) on desktop and Android; the Android launcher already used the Alfred bitmap foreground on a black background.
- **Listen Together no longer tries a fake server:** the placeholder `wss://listen.alfred.example/ws` default (and the leftover upstream server name "The Meowery") caused room creation to fail with "Connection error". The default is now unconfigured: Listen Together shows a clear "not configured" state until you add your own `wss://` server in settings, and installs that had saved the old placeholder are migrated automatically.
- **CI/release pipeline fixed:** the website job no longer tries to deploy to GitHub Pages (which was never enabled — HTTP 404); the site is hosted on Vercel. Workflow concurrency no longer cancels in-flight platform builds (this cancelled the macOS arm64 job), and the release job now publishes only when Android, Windows, macOS (arm64 + x64), and Linux all succeed — no more partial/stale assets. Releases now include `SHA256SUMS` and use these notes.

## Downloads

- Android: `Alfred.apk`
- Windows: `Alfred-windows.zip` (portable) and `Alfred-Setup-windows-x64.exe` (installer)
- macOS: `Alfred-macos-arm64.dmg`, `Alfred-macos-x64.dmg`
- Linux: `Alfred-linux-x64.AppImage`
- Verify with `SHA256SUMS`.

## Upgrade notes

Alfred uses new identifiers (`com.alfred.music` on Android, `com.alfred.AlfredApp` on iOS, `com.alfred.desktop` on desktop/Linux), so it installs alongside — not over — Simply Music/Batcave builds. Export a backup from the old app and restore it in Alfred if you want your library. GPL-3.0; see `LICENSE` and `NOTICE.md`.

Website: https://alfred-music.vercel.app (hosted on Vercel; binaries are distributed here on GitHub Releases).
