# Changelog

## 2026.12.2

- Fixed: the combined jars did not work on most Minecraft versions. There is now one jar for each mod loader and Minecraft version.
- Fixed: on Forge, the mod's textures, models and other files were not loaded.
- Fixed: crash at the title screen on 26.3 (and wrong glyph uploads on 26.2) on all loaders.

## 2026.12.1
- Initial release of **SmootherFont** (`com.itmecasey.smootherfont`) with combined loader JARs for **Fabric**, **NeoForge**, and **Forge** supporting Minecraft **1.21.1**, **26.1.2**, **26.2**, and **26.3**.
- Includes **8 bundled TrueType fonts**:
  - **Minecraft Smooth** (smooth vector recreation of Minecraft's default font)
  - **Inter** (clean UI sans-serif)
  - **Roboto** (geometric sans-serif)
  - **Open Sans** (humanist sans-serif)
  - **Nunito** (rounded sans-serif)
  - **Noto Serif** (classic serif)
  - **Merriweather** (high-readability serif)
  - **JetBrains Mono** (crisp monospace)
- Smooth GUI-scale-matched glyph rasterization with `FilterMode.LINEAR` atlas sampling for crisp, non-chunky text at any scale.
- In-game **SmootherFont Settings** screen for live font switching, scale, vertical offset, line spacing, shadow, and oversampling controls.
