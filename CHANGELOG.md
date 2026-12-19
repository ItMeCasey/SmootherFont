# Changelog

## 2026.12.3

- Updated **Minecraft Smooth** with a proportionalized, baseline-normalized smooth vector font based on Miracode (SIL OFL 1.1) and tuned vanilla-matched letter spacing.
- Fixed bold text rendering hollow/outlined by estimating stem-proportional bold offsets and switching glyph uploads to straight-alpha white `RGBA` with a 1 px transparent-white border.
- Moved settings into `config/smootherfont/` using each loader's standard config spec (`ModConfigSpec` with NeoForge's built-in config screen, `ForgeConfigSpec` on Forge, and `smootherfont-client.json` on Fabric) with automatic one-time migration from legacy `config/smootherfont.json`.
- Fixed the NeoForge 26.x `logoFile` deprecation warning by using `iconFile` on 26.1.2–26.3 while keeping `logoFile` on 1.21.1.
- Added a bold sample to the in-game settings preview bar.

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
