# Alfred visual identity

Alfred is named for the butler: discreet, precise, impeccably presented. The mark keeps that noir character — a mechanical bat wrapped around a music note, gunmetal wings, ember-orange light trails, and violet wing accents — and the system around it stays black, gold, and ember so the logo, app icons, and web/docs UI read as one family.

## The mark

- **Master (use this):** `alfred-master-1024.png` — the supplied emblem centered on pure black at 1024×1024. The 2048 version (`alfred-master-2048.png`) is for iOS. Always place the master on black (`#000000`); never recolor, outline, or stretch it.
- **Transparent mark:** `alfred-mark-transparent.png` — background removed by flood-fill for overlays on dark UI. The emblem's darkest metal is close to black, so prefer the master on black whenever you control the background.
- **Adaptive foreground:** `alfred-logo-foreground-1024.png` — emblem scaled to ~62% width inside the Android adaptive-icon safe zone, on transparency, over the black `ic_launcher_background`.
- **Wordmark:** set “Alfred” in the UI font already used by the app/website (Space Grotesk on the website, system sans in-app). No separate logotype file is supplied; do not typeset text into the emblem itself.

## Color

| Token | Hex | Use |
| --- | --- | --- |
| Noir black | `#000000` | App icon background, hero sections, splash |
| Butler gold | `#D4AF37` | Primary accent, links, highlights (website `--g`) |
| Pale gold | `#F3D27A` | Hover/emphasis (`--h`) |
| Ember | `#FF8A1E` (sampled from logo trails) | Sparing highlights that must echo the mark |
| Violet accent | `#8B5CF6` (sampled from wing lights) | Tiny details only; never a background |
| Gunmetal | `#1A1D23` | Cards/panels on black (`#0A0A0A` in website CSS) |
| Paper | `#F5F2EB` | Primary text on black (`--t`) |
| Muted | `#A39E93` | Secondary text (`--m`) |

## Icon assets (generated from the master)

| Slot | File | Size |
| --- | --- | --- |
| Shared Compose logo | `shared/src/commonMain/composeResources/drawable/logo.png` | 1024×1024 |
| Desktop window/installer | `desktopApp/src/desktopMain/resources/logo.png` / `logo.ico` / `logo.icns` | 1024 / multi-size ICO / multi-size ICNS |
| Android adaptive foreground | `androidApp/src/main/res/drawable-nodpi/alfred_logo.png` via `ic_launcher_foreground.xml` | 1024×1024 |
| iOS default app icon | `iosApp/Assets.xcassets/AppIcon.appiconset/AppIcon.png` | 2048×2048 |
| Flatpak | `flatpak/com.alfred.desktop.png` / `.svg` | 512×512 / embedded master |
| Website | `website/assets/alfred.png`, `website/assets/icon.svg`, `assets/brand/*` | 1024 / 512-embed / favicons |

Alternate Android/iOS icon sets already in the tree (Aurum, Ember, Palestine, Pride, etc. under `mipmap-anydpi-v26/` and `Assets.xcassets/`) are unchanged — Alfred is the new default (`ic_launcher`, `AppIcon`), not a replacement for user-selectable themes.

## Rules

- Minimum clear space: one quarter of the emblem width on all sides. Minimum size: 24 px digital (use `favicon-32.png` below 48 px).
- On light backgrounds use the transparent mark only if contrast holds; otherwise put the black master tile behind it.
- Favicon set: `favicon-16.png`, `favicon-32.png`, `favicon-48.png`, `apple-touch-icon.png` (180×180) in `branding/` and `assets/brand/`.
- Regenerate derivatives with Pillow from `alfred-master-1024.png` (Lanczos downscale); do not upscale small files. `scripts/gen_icons.py` derives installer variants from `desktopApp/.../logo.png` — run it after replacing the master.
