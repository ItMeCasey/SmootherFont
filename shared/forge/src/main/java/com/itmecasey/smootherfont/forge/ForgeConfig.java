package com.itmecasey.smootherfont.forge;

import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.itmecasey.smootherfont.core.SmootherFontConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * ForgeConfigSpec definition for SmootherFont (config/smootherfont/smootherfont-client.toml).
 * Migrates legacy config/smootherfont.json once if present.
 */
public final class ForgeConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("SmootherFont");

    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.ConfigValue<String> ACTIVE_FONT_ID;
    private static final ForgeConfigSpec.DoubleValue FONT_SCALE;
    private static final ForgeConfigSpec.DoubleValue VERTICAL_OFFSET;
    private static final ForgeConfigSpec.DoubleValue OVERSAMPLE;
    private static final ForgeConfigSpec.IntValue ATLAS_SIZE;

    private static final ForgeConfigSpec.EnumValue<SmootherFontConfig.RenderMode> RENDER_MODE;
    private static final ForgeConfigSpec.EnumValue<SmootherFontConfig.ShadowStyle> SHADOW_STYLE;
    private static final ForgeConfigSpec.DoubleValue SHADOW_OPACITY;
    private static final ForgeConfigSpec.BooleanValue SMOOTH_WORLD_TEXT;

    private static final ForgeConfigSpec.BooleanValue REPLACE_DEFAULT;
    private static final ForgeConfigSpec.BooleanValue REPLACE_UNIFORM;
    private static final ForgeConfigSpec.BooleanValue REPLACE_ALT;

    private static SmootherFontConfig pendingMigration;
    private static Path pendingLegacyPath;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.push("font");
        ACTIVE_FONT_ID = b.comment("Active font family ID (e.g. inter, minecraft_smooth, open_sans, nunito, noto_serif, eb_garamond, roboto_slab, jetbrains_mono, or custom_*).")
                .define("activeFontId", "inter");
        FONT_SCALE = b.comment("Global font scale multiplier (0.75 - 1.50).")
                .defineInRange("fontScale", 1.0, 0.75, 1.50);
        VERTICAL_OFFSET = b.comment("Vertical baseline offset in GUI pixels (-2.0 - 2.0).")
                .defineInRange("verticalOffset", 0.0, -2.0, 2.0);
        OVERSAMPLE = b.comment("Oversampling factor for rasterized glyph smoothness (2.0 - 8.0).")
                .defineInRange("oversample", 4.0, 2.0, 8.0);
        ATLAS_SIZE = b.comment("Glyph atlas texture size (1024, 2048, or 4096).")
                .defineInRange("atlasSize", 2048, 1024, 4096);
        b.pop();

        b.push("rendering");
        RENDER_MODE = b.comment("Font rasterization mode.")
                .defineEnum("renderMode", SmootherFontConfig.RenderMode.SDF_SMOOTH);
        SHADOW_STYLE = b.comment("Text drop shadow style.")
                .defineEnum("shadowStyle", SmootherFontConfig.ShadowStyle.VANILLA);
        SHADOW_OPACITY = b.comment("Drop shadow opacity multiplier (0.0 - 1.0).")
                .defineInRange("shadowOpacity", 0.25, 0.0, 1.0);
        SMOOTH_WORLD_TEXT = b.comment("Apply smooth font rendering to in-world text (signs, nametags, etc.).")
                .define("smoothWorldText", true);
        b.pop();

        b.push("targets");
        REPLACE_DEFAULT = b.comment("Replace Minecraft's default UI and chat font.")
                .define("replaceDefault", true);
        REPLACE_UNIFORM = b.comment("Replace Minecraft's uniform/unicode fallback font.")
                .define("replaceUniform", true);
        REPLACE_ALT = b.comment("Replace Minecraft's enchanting table (alt) font.")
                .define("replaceAlt", false);
        b.pop();

        SPEC = b.build();
    }

    private ForgeConfig() {}

    public static void prepareMigration(Path configDir) {
        Path legacyJson = configDir.resolve(SmootherFontConfig.LEGACY_FILE_NAME);
        Path tomlPath = configDir.resolve(SmootherFontConfig.CONFIG_SUBDIR).resolve("smootherfont-client.toml");
        if (Files.exists(legacyJson) && !Files.exists(tomlPath)) {
            SmootherFontConfig legacy = SmootherFontConfig.readLegacyJson(legacyJson);
            if (legacy != null) {
                pendingMigration = legacy;
                pendingLegacyPath = legacyJson;
            }
        }
    }

    public static void onConfigLoadOrReload(ModConfig config) {
        if (config.getSpec() != SPEC) {
            return;
        }
        if (pendingMigration != null) {
            SmootherFontConfig legacy = pendingMigration;
            Path legacyPath = pendingLegacyPath;
            pendingMigration = null;
            pendingLegacyPath = null;
            writeFrom(legacy);
            SPEC.save();
            if (legacyPath != null) {
                try {
                    Path migrated = legacyPath.resolveSibling(SmootherFontConfig.LEGACY_FILE_NAME + ".migrated");
                    if (!Files.exists(migrated)) {
                        Files.move(legacyPath, migrated);
                    }
                } catch (Exception e) {
                    LOGGER.warn("Could not rename migrated config {}: {}", legacyPath, e.getMessage());
                }
            }
        }
        if (SmootherFontRuntime.isInitialized()) {
            SmootherFontRuntime.get().applyExternalConfig(toConfig());
        }
    }

    public static void saveFrom(SmootherFontConfig src) {
        if (src == null || !SPEC.isLoaded()) {
            return;
        }
        writeFrom(src);
        SPEC.save();
    }

    private static void writeFrom(SmootherFontConfig src) {
        src.clamp();
        ACTIVE_FONT_ID.set(src.activeFontId);
        FONT_SCALE.set((double) src.fontScale);
        VERTICAL_OFFSET.set((double) src.verticalOffset);
        OVERSAMPLE.set((double) src.oversample);
        ATLAS_SIZE.set(src.atlasSize);
        RENDER_MODE.set(src.renderMode);
        SHADOW_STYLE.set(src.shadowStyle);
        SHADOW_OPACITY.set((double) src.shadowOpacity);
        SMOOTH_WORLD_TEXT.set(src.smoothWorldText);
        REPLACE_DEFAULT.set(src.replaceDefault);
        REPLACE_UNIFORM.set(src.replaceUniform);
        REPLACE_ALT.set(src.replaceAlt);
    }

    public static SmootherFontConfig toConfig() {
        SmootherFontConfig cfg = new SmootherFontConfig();
        cfg.activeFontId = ACTIVE_FONT_ID.get();
        cfg.fontScale = FONT_SCALE.get().floatValue();
        cfg.verticalOffset = VERTICAL_OFFSET.get().floatValue();
        cfg.oversample = OVERSAMPLE.get().floatValue();
        cfg.atlasSize = ATLAS_SIZE.get();
        cfg.renderMode = RENDER_MODE.get();
        cfg.shadowStyle = SHADOW_STYLE.get();
        cfg.shadowOpacity = SHADOW_OPACITY.get().floatValue();
        cfg.smoothWorldText = SMOOTH_WORLD_TEXT.get();
        cfg.replaceDefault = REPLACE_DEFAULT.get();
        cfg.replaceUniform = REPLACE_UNIFORM.get();
        cfg.replaceAlt = REPLACE_ALT.get();
        cfg.clamp();
        return cfg;
    }
}
