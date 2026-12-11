# Architecture & Building

## Project Structure

- `core/` — Pure Java 21 library (`SmootherFontConfig`, `FontFamily`, `FontRegistry`, `TrueTypeFontFace` using LWJGL `STBTruetype`, `AtlasPage`), plus the 8 bundled `.ttf` assets and `icon.png`. Tested via `:core:test`.
- `shared/common/` — Loader-agnostic `SmootherFontRuntime` and `SmootherFontMixinPlugin` (version-gating `IMixinConfigPlugin`).
- `shared/v1_21_1/` — Minecraft `1.21.1` adapter (`FontSetMixin`, `SmootherGlyphProvider`, `SmootherFontScreen`, `OptionsScreenMixin`).
- `shared/v26_x/` — Minecraft `26.1.2` adapter (`FontManagerMixin`, `FontTextureMixin`, `SmootherGlyphProvider`, `SmootherFontScreen`, `OptionsScreenMixin`).
- `shared/v26_2/` — Minecraft `26.2` adapter (`setScreenAndShow`, 6-arg `writeToTexture`).
- `shared/v26_3/` — Minecraft `26.3` adapter (`com.mojang.renderpearl.api.textures.GpuTexture`).
- `shared/fabric/`, `shared/neoforge/`, `shared/forge/` — Loader entrypoints and mod metadata.
- `versions/*` — 12 Gradle subprojects (`{fabric, neoforge, forge} × {1_21_1, 26_1_2, 26_2, 26_3}`).

## How Combined JARs Work

Minecraft `1.21.1` uses mapped/obfuscated internals while `26.1.2–26.3` ship unobfuscated with evolving rendering APIs. Each loader's combined JAR packages `:core` and the 8 font files once, alongside isolated versioned adapter packages (`v1_21_1`, `v26_x`, `v26_2`, `v26_3`).

At startup, `SmootherFontMixinPlugin` reads Minecraft's `version.json` resource (without loading any Minecraft classes) and returns only the active version's Mixins from `getMixins()`.

## Building Locally

Requires **JDK 21** and **JDK 25** installed:

```bash
./gradlew :core:test buildCombinedJars
```

Output JARs are written to `build/libs/`:
- `SmootherFont-fabric-1.21.1-26.3-<version>.jar`
- `SmootherFont-neoforge-1.21.1-26.3-<version>.jar`
- `SmootherFont-forge-1.21.1-26.3-<version>.jar`
