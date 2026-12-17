![SmootherFont Banner](branding/banners/banner.png)

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/5yVZMNKFp6)

# SmootherFont

Smooth-scaling TrueType font rendering for Minecraft (**Fabric**, **NeoForge**, and **Forge**) across **1.21.1**, **26.1.2**, **26.2**, and **26.3** — packaged as **one combined `.jar` per mod loader**.

![Features](branding/banners/h_features.png)

- **Global Text Replacement**: Replaces UI, chat, tooltips, books, signs, nametags, and modded screens with your chosen font.
- **Smooth Scaling**: Uses high-DPI oversampled `STBTruetype` rasterization with hardware bilinear filtering (`FilterMode.LINEAR` / `GL_LINEAR`) so text stays crisp at any GUI scale or 3D world distance.
- **Automatic Vanilla Fallback**: Any glyph not present in the active font (CJK, emoji, keybind icons, resource-pack symbols) automatically falls back to Minecraft's default/uniform providers.
- **Live Hot-Swapping**: Switch fonts, adjust scale, vertical offset, or oversample smoothness from **Options → SmootherFont** with instant reload.
- **Custom User Fonts**: Drop any `.ttf` or `.otf` file into `config/smootherfont/fonts/` to use it in-game.

![Font Families](branding/banners/h_fonts.png)

| Font Family | Category | Notes |
|---|---|---|
| **Minecraft Smooth** | Sans-Serif | Smooth vector recreation of Minecraft's classic pixel font |
| **Inter** | Sans-Serif | Clean neo-grotesque UI font (default) |
| **Open Sans** | Sans-Serif | Warm, classic humanist sans-serif |
| **Nunito** | Rounded Sans | Soft, friendly rounded terminals |
| **Noto Serif** | Serif | Crisp, balanced serif for books, lore, and RPG UIs |
| **EB Garamond** | Serif | Classical literary/fantasy serif |
| **Roboto Slab** | Slab Serif | Sturdy geometric slab-serif |
| **JetBrains Mono** | Monospace | Aligned monospace for F3 debug, coordinates, and numbers |

![Install & Versions](branding/banners/h_install.png)

1. Download the combined `.jar` for your mod loader (**Fabric**, **NeoForge**, or **Forge**) from the [Releases](https://github.com/ItMeCasey/SmootherFont/releases) page.
2. Place it in your `.minecraft/mods/` folder. Each loader `.jar` supports **1.21.1**, **26.1.2**, **26.2**, and **26.3**.
3. Open **Options → SmootherFont** (top-right button) to pick your font family and settings.

## Build

Requires **JDK 21** (for `:core` and `1.21.1`) and **JDK 25** (for `26.1.2`–`26.3`):

```bash
./gradlew :core:test buildCombinedJars
```

The 3 combined loader JARs are output to `build/libs/`:
- `SmootherFont-fabric-1.21.1-26.3-<version>.jar`
- `SmootherFont-neoforge-1.21.1-26.3-<version>.jar`
- `SmootherFont-forge-1.21.1-26.3-<version>.jar`
