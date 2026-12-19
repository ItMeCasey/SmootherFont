# Project Status
<!-- status-format: 1 -->
Updated: 2026-12-19
Summary: 2026.12.3 replaces Minecraft Smooth with a proportional Miracode-based vector font, fixes hollow bold text, moves configs into config/smootherfont/ using standard loader specs, and fixes the NeoForge 26.x logoFile warning.
Spend: none

## Open issues
- [ ] Settings screen: Done reloads resources again after a font selection already reloaded them; it should not reload twice (reported by Casey 2026-12-13; fix not started, on hold) (w:2)

## Releases
- [x] 2026.12.3 tagged (w:5)
- [x] 2026.12.2 tagged (w:5)
- [x] 2026.12.1 tagged (w:5)

## Fixes in 2026.12.3
- [x] Replaced Minecraft Smooth with proportionalized, baseline-normalized Miracode (SIL OFL 1.1) and loosened letter spacing (w:3)
- [x] Fixed hollow/outlined bold text via stem-proportional bold offsets and straight-alpha RGBA glyph uploads (w:3)
- [x] Moved settings into `config/smootherfont/` with NeoForge `ModConfigSpec`, Forge `ForgeConfigSpec`, Fabric JSON, and one-time legacy migration (w:3)
- [x] Fixed NeoForge 26.x `logoFile` deprecation warning using `iconFile` on 26.1.2-26.3 (w:1)

## Fixes in 2026.12.2
- [x] One release jar per loader and Minecraft version; loads to the title screen on every build, released as 2026.12.2 (w:3)
- [x] Glyph upload crash on 26.2 and 26.3 fixed on all loaders, released as 2026.12.2 (w:3)
