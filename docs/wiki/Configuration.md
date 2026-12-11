# Configuration

## In-Game Settings Screen

Click **Options → SmootherFont** (the button in the top-right corner of Minecraft's Options screen, accessible from both the Title Screen and the Pause Menu).

- **Font Family List** (left column): Paginated list of all 8 bundled fonts plus any custom `.ttf`/`.otf` fonts discovered in `config/smootherfont/fonts/`. Clicking a font applies and reloads immediately.
- **Font Scale** (`0.75x` – `1.50x`): Adjusts rendered glyph size relative to Minecraft's default UI scale.
- **Vertical Offset** (`-2.0` to `+2.0 px`): Fine-tunes baseline alignment.
- **Smoothness (Oversample)** (`2x` – `8x`): Controls internal rasterization resolution before hardware linear filtering (`FilterMode.LINEAR` / `GL_LINEAR`).
- **Replace Default** (`ON`/`OFF`): Replaces `minecraft:default` (menus, chat, tooltips, signs, nametags, modded UIs).
- **Replace Uniform** (`ON`/`OFF`): Replaces `minecraft:uniform` (small/Unicode text).
- **Replace Enchanting Alt** (`ON`/`OFF`): Optionally replaces `minecraft:alt` (enchanting table runes; off by default).
- **Apply & Save / Done**: Saves `config/smootherfont.json` and reloads font atlases live with no restart required.

## Config File (`config/smootherfont.json`)

```json
{
  "activeFontId": "inter",
  "fontScale": 1.0,
  "verticalOffset": 0.0,
  "renderMode": "SDF_SMOOTH",
  "shadowStyle": "VANILLA",
  "shadowOpacity": 0.25,
  "replaceDefault": true,
  "replaceUniform": true,
  "replaceAlt": false,
  "smoothWorldText": true,
  "atlasSize": 2048,
  "oversample": 4.0
}
```
