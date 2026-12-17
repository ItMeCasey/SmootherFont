![SmootherFont](https://raw.githubusercontent.com/ItMeCasey/SmootherFont/main/branding/banners/banner.png)

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/5yVZMNKFp6)

**Smooth-scaling TrueType fonts for Minecraft — 8 curated font families with live in-game switching.**

SmootherFont replaces Minecraft's pixelated bitmap text across menus, chat, tooltips, books, signs, nametags, and modded UIs with crisp, high-DPI oversampled typography that scales cleanly at any GUI scale. Each mod loader ships as a **single combined `.jar`** supporting **1.21.1, 26.1.2, 26.2, and 26.3**.

![Features](https://raw.githubusercontent.com/ItMeCasey/SmootherFont/main/branding/banners/h_features.png)

- **Smooth Scaling at Any Size:** Uses LWJGL's `STBTruetype` with high-DPI oversampling (`2x`–`8x`) and hardware bilinear filtering (`FilterMode.LINEAR` / `GL_LINEAR`) so curves and diagonals stay sharp on 2D UIs and 3D world signs/nametags alike.
- **Global Text Replacement:** Replaces `minecraft:default`, `minecraft:uniform`, and optionally `minecraft:alt` (enchanting table runes) across vanilla and modded screens.
- **Automatic Vanilla Fallback:** Missing glyphs (CJK characters, emoji, keybind badges, or resource-pack custom icons) seamlessly fall back to Minecraft's built-in font providers — never `□` tofu boxes.
- **Live Hot-Swapping:** Open **Options → SmootherFont** (top-right button) to preview and switch fonts, scale (`0.75x`–`1.50x`), vertical offset, and smoothness without restarting the game.
- **Bring Your Own Fonts:** Drop any `.ttf` or `.otf` file into `.minecraft/config/smootherfont/fonts/` and select it directly in-game.

![Font Families](https://raw.githubusercontent.com/ItMeCasey/SmootherFont/main/branding/banners/h_fonts.png)

| Font Family | Category | Style & Use |
|---|---|---|
| **Minecraft Smooth** | Sans-Serif | Smooth vector recreation of Minecraft's classic pixel font |
| **Inter** | Sans-Serif | Clean neo-grotesque UI font (default) |
| **Open Sans** | Sans-Serif | Warm, classic humanist sans-serif |
| **Nunito** | Rounded Sans | Soft, friendly rounded terminals |
| **Noto Serif** | Serif | Crisp, balanced serif for books, lore, and RPG UIs |
| **EB Garamond** | Serif | Classical literary/fantasy serif |
| **Roboto Slab** | Slab Serif | Sturdy geometric slab-serif |
| **JetBrains Mono** | Monospace | Aligned monospace for F3 debug, coordinates, and numbers |

![Configuration](https://raw.githubusercontent.com/ItMeCasey/SmootherFont/main/branding/banners/h_config.png)

- Click **Options → SmootherFont** from the Title Screen or Pause Menu.
- Choose any of the 8 bundled fonts (or your own custom `.ttf`/`.otf` fonts), adjust **Font Scale**, **Vertical Offset**, and **Smoothness (Oversample)**, and click **Apply & Save** for an instant live reload.
- Settings are stored in `config/smootherfont.json`.

![Install & Versions](https://raw.githubusercontent.com/ItMeCasey/SmootherFont/main/branding/banners/h_install.png)

| Loader | Supported Minecraft Versions | File |
|---|---|---|
| **Fabric** | 1.21.1, 26.1.2, 26.2, 26.3 | `SmootherFont-fabric-1.21.1-26.3-<version>.jar` |
| **NeoForge** | 1.21.1, 26.1.2, 26.2, 26.3 | `SmootherFont-neoforge-1.21.1-26.3-<version>.jar` |
| **Forge** | 1.21.1, 26.1.2, 26.2, 26.3 | `SmootherFont-forge-1.21.1-26.3-<version>.jar` |

**Client-side only** — drop the combined `.jar` for your mod loader into `.minecraft/mods/`. No server installation required.

**Can I use it in my modpack?** Yes, it is MIT licensed.

Source and issues on [GitHub](https://github.com/ItMeCasey/SmootherFont).
