# Bundled Font Families

SmootherFont ships with **8 open-license font families** bundled directly inside the mod JAR:

| # | ID | Display Name | Category | Description |
|---|---|---|---|---|
| 1 | `minecraft_smooth` | **Minecraft Smooth** | Sans-Serif | Smooth vector recreation of Minecraft's classic pixel font (based on Miracode, proportionalized for Minecraft UI, SIL OFL 1.1). |
| 2 | `inter` | **Inter** | Sans-Serif | Clean geometric neo-grotesque sans-serif designed for crisp UI legibility (default). |
| 3 | `open_sans` | **Open Sans** | Sans-Serif | Warm humanist sans-serif with open, friendly letterforms. |
| 4 | `nunito` | **Nunito** | Rounded Sans | Well-balanced rounded sans-serif with soft terminals. |
| 5 | `noto_serif` | **Noto Serif** | Serif | Balanced, high-contrast serif ideal for books, signs, and RPG UIs. |
| 6 | `eb_garamond` | **EB Garamond** | Serif | Classical Renaissance serif with timeless literary character. |
| 7 | `roboto_slab` | **Roboto Slab** | Slab Serif | Sturdy geometric slab-serif that pairs naturally with Minecraft. |
| 8 | `jetbrains_mono` | **JetBrains Mono** | Monospace | Crisp monospace font for aligned numbers, F3 debug, and chat (includes Italic). |

## Fallback Behavior

If a character is not present in the active font (such as CJK characters, emoji, keybind icons, or custom resource-pack symbols), SmootherFont returns `null` from `SmootherGlyphProvider.getGlyph`, allowing Minecraft's `FontSet` to fall back automatically to vanilla's built-in glyph providers.
