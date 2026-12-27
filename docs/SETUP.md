# Fresh-start setup: GitHub, Releases, and Vercel

This guide creates the new **Alfred** repository from this rebranded tree. It assumes the previous GitHub repo and Vercel deployment were deleted, so nothing is migrated — `batcave-complete.zip` (rebranded) is the source of truth. Replace `hacker789official` everywhere below, including in `README.md`, `.github/workflows/build.yml`, `packaging/release.json`, and `website/index.html` (`__REPO__` is filled automatically by CI/Vercel).

## 1. Create the GitHub repository and push

```bash
# 1a. Create an EMPTY repo named "alfred" on github.com (no README, no .gitignore — this tree has both).
# 1b. From the root of this tree:
git init -b main
git add -A
git commit -m "Alfred: fresh-start rebrand from Simply Music / Batcave codebase"
git remote add origin https://github.com/hacker789official/alfred.git
git push -u origin main
```

Notes:

- The tree already contains a `.gitignore`; do not commit `local.properties`, keystores, `build/`, or `dist/`.
- Keep `LICENSE`, `NOTICE.md`, and everything under `shared/src/commonMain/composeResources/files/licenses/` exactly as shipped. The GPL requires them with every copy.
- Set the repo description/topics, e.g. “Alfred — Kotlin Multiplatform music player (Android, desktop, iOS)”. Enable GitHub Pages only if you prefer it over Vercel (the workflow already supports both; see §4).

## 2. Android signing secrets (optional, strongly recommended)

The Android CI job builds a **signed release APK** only when these four repository secrets exist; otherwise it builds a test APK named `Alfred-TEST.apk` and warns that it will not be published:

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | Base64 of your release `.keystore` (`base64 -w0 release.keystore`) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias |
| `KEY_PASSWORD` | Key password |

Generate a keystore once and back it up offline. Losing it means users cannot upgrade in place (the `applicationId` is `com.alfred.music`, new for Alfred — see the rebrand summary for upgrade implications).

## 3. First release

```bash
# Bump appVersion in gradle.properties first (currently 1.0.0), then:
git tag v1.0.0
git push origin v1.0.0
```

What happens next depends on how you trigger it:

- **Pushing to `main`** runs `.github/workflows/build.yml`, which builds Android (`foss` release, or debug test APK without secrets), Windows portable ZIP + Inno Setup installer, macOS DMGs (arm64 + x64), and the Linux AppImage, uploads them as artifacts, then the `release` job creates/updates the GitHub Release `v<appVersion>` titled “Alfred <version>” and uploads every artifact with `--clobber`.
- **Manual release:** run the same workflow via “Actions → Build Batcave → Run workflow” (the display name still says Batcave in the file header `name:` — rename it to `Build Alfred` when you first edit the repo; the job logic is unaffected), or upload manually:

```bash
gh release create v1.0.0 --title "Alfred 1.0.0" --notes-file RELEASE_NOTES.md
gh release upload v1.0.0 Alfred.apk Alfred-windows.zip Alfred-Setup-windows-x64.exe Alfred-macos-arm64.dmg Alfred-macos-x64.dmg Alfred-linux-x64.AppImage
sha256sum Alfred* > SHA256SUMS
gh release upload v1.0.0 SHA256SUMS
```

Release notes template: see [`RELEASE_NOTES.md`](../RELEASE_NOTES.md) at the repo root. Regenerate `packaging/release.json` hashes/URLs from the new artifacts before publishing them anywhere (the checked-in values are pre-rebrand and flagged with a `_note`).

Packaging guidance:

- **Android:** one universal APK per flavor. Debug APKs include debugging dependencies — never measure or ship them as releases. `standard` vs `foss` flavors differ in bundled services; CI publishes the `foss` release build.
- **Windows:** portable ZIP (`Alfred-Desktop-Windows.zip` → workflow renames to `Alfred-windows.zip`) plus the Inno Setup installer built from `packaging/windows/installer.iss` with `/DAppVersion=<appVersion>`.
- **macOS:** DMGs from `:desktopApp:packageReleaseDmg`. Unsigned/notarized builds trigger Gatekeeper (“Open Anyway” in Privacy & Security).
- **Linux:** AppImage via `scripts/build_appimage.sh` → `dist/Alfred.AppImage`; Flatpak (`make flatpak-bundle`) and AUR (`aur/`) recipes are in-tree but are not built by `build.yml`.
- **iOS:** not built by CI. On macOS: `./scripts/build_ios.sh --ipa` produces an ad-hoc-signed `dist/Alfred.ipa` that still needs signing/sideloading before device install.

## 4. Vercel (landing page only)

Vercel hosts the static site in `website/` (`index.html`, `vercel.json`, `assets/`). It does **not** build Kotlin Multiplatform, FFmpeg natives, or Android/desktop binaries — those ship exclusively via GitHub Releases (§3).

```bash
# Option A: Vercel CLI
npm i -g vercel
cd website && vercel        # follow prompts; accept defaults (framework: Other, root: website/)
vercel --prod

# Option B: dashboard — New Project → import hacker789official/alfred →
# Root Directory: website → Framework Preset: Other → Deploy.
```

`website/vercel.json` already sets `cleanUrls`, `outputDirectory: "."`, security headers, asset caching, and a build command that substitutes `__REPO__` with `$VERCEL_GIT_REPO_OWNER/$VERCEL_GIT_REPO_SLUG`, so download links point at the new repo automatically. No environment variables are required. If you instead enable GitHub Pages, the `website` job in `build.yml` does the same substitution and deploys `website/` — use one host, not both, to avoid split download links.

## What Vercel hosts vs. what GitHub Releases distributes

| | Vercel | GitHub Releases |
| --- | --- | --- |
| Content | `website/` landing page (HTML/CSS/JS, logo, favicons) | Android APK, Windows ZIP/installer, macOS DMGs, Linux AppImage, `SHA256SUMS`, release notes |
| Built by | Vercel static hosting (no Gradle) | GitHub Actions `build.yml` on Java 25 runners (Android/Windows/macOS/Linux) |
| Updated by | Every push to `main` (if Git-connected) or `vercel --prod` | Tag `v<appVersion>` / `main` push via the `release` job |

## Manual-verification flags from the rebrand

These were changed mechanically and **must** be confirmed by a human before shipping (details in the delivery summary):

1. **Android `applicationId`** `com.simplymusic.music` → `com.alfred.music`: installs as a new app; existing installs will not upgrade in place and data will not migrate automatically.
2. **Namespaces/packages** `com.simplymusic.*` → `com.alfred.*` (Android, shared, opus, desktop, Room schema directory `shared/schemas/com.alfred.shared.db.MusicDatabase/`): verify backup/restore compatibility.
3. **iOS bundle IDs** `com.simplymusic.SimplyMusicApp` → `com.alfred.AlfredApp` (+ `.widget`, app group `group.com.alfred.AlfredApp`): update provisioning/signing and any sideloading source.
4. **Desktop IDs** Flatpak/AUR `com.alfred.desktop`, macOS `bundleID com.alfred.desktop`, URL schemes `alfred` / `alfred-auth`, env vars `ALFRED_*`, Gradle properties `alfred.debug`, `alfred.verifyPackaging`, `alfred.desktop.arch`: re-register file/URL associations on user machines.
5. **Storage paths** (e.g. `%LOCALAPPDATA%/Alfred`, `~/.local/state/alfred/logs`, backup exclusions `Alfred/Downloads`): existing user data under the old `SimplyMusic` folders is not auto-migrated.
6. **Signing:** Android keystore, Windows code-signing, and Apple provisioning must be re-issued or re-associated for the new IDs; none were changed in this tree beyond identifiers.
