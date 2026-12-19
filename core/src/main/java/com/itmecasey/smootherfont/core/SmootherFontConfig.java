package com.itmecasey.smootherfont.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistent client configuration for SmootherFont, shared across all mod loaders and versions.
 */
public class SmootherFontConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("SmootherFont");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final String CONFIG_SUBDIR = "smootherfont";
    public static final String CONFIG_FILE_NAME = "smootherfont-client.json";
    public static final String LEGACY_FILE_NAME = "smootherfont.json";
    public static final String TOML_RELATIVE_PATH = "smootherfont/smootherfont-client.toml";

    public enum RenderMode {
        SDF_SMOOTH("SDF Smooth"),
        HIGH_DPI_ATLAS("High-DPI Atlas");

        private final String displayName;

        RenderMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum ShadowStyle {
        VANILLA("Vanilla Drop"),
        SOFT("Soft"),
        NONE("None");

        private final String displayName;

        ShadowStyle(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public String activeFontId = "inter";
    public float fontScale = 1.0f;
    public float verticalOffset = 0.0f;
    public RenderMode renderMode = RenderMode.SDF_SMOOTH;
    public ShadowStyle shadowStyle = ShadowStyle.VANILLA;
    public float shadowOpacity = 0.25f;
    public boolean replaceDefault = true;
    public boolean replaceUniform = true;
    public boolean replaceAlt = false;
    public boolean smoothWorldText = true;
    public int atlasSize = 2048;
    public float oversample = 4.0f;

    public void clamp() {
        if (activeFontId == null || activeFontId.isBlank()) {
            activeFontId = "inter";
        }
        fontScale = Math.max(0.75f, Math.min(1.50f, fontScale));
        verticalOffset = Math.max(-2.0f, Math.min(2.0f, verticalOffset));
        shadowOpacity = Math.max(0.0f, Math.min(1.0f, shadowOpacity));
        if (renderMode == null) {
            renderMode = RenderMode.SDF_SMOOTH;
        }
        if (shadowStyle == null) {
            shadowStyle = ShadowStyle.VANILLA;
        }
        if (atlasSize != 1024 && atlasSize != 2048 && atlasSize != 4096) {
            atlasSize = 2048;
        }
        oversample = Math.max(2.0f, Math.min(8.0f, oversample));
    }

    public static Path getConfigFile(Path configDir) {
        return configDir.resolve(CONFIG_SUBDIR).resolve(CONFIG_FILE_NAME);
    }

    public static SmootherFontConfig readLegacyJson(Path legacyFile) {
        if (!Files.exists(legacyFile)) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(legacyFile, StandardCharsets.UTF_8)) {
            SmootherFontConfig loaded = GSON.fromJson(reader, SmootherFontConfig.class);
            if (loaded != null) {
                loaded.clamp();
                return loaded;
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to read legacy config {}: {}", legacyFile, e.getMessage());
        }
        return null;
    }

    public static SmootherFontConfig load(Path configDir) {
        Path file = getConfigFile(configDir);
        Path legacyFile = configDir.resolve(LEGACY_FILE_NAME);
        if (!Files.exists(file) && Files.exists(legacyFile)) {
            SmootherFontConfig migrated = readLegacyJson(legacyFile);
            if (migrated != null) {
                migrated.save(configDir);
                try {
                    Path migratedPath = legacyFile.resolveSibling(LEGACY_FILE_NAME + ".migrated");
                    if (!Files.exists(migratedPath)) {
                        Files.move(legacyFile, migratedPath);
                    }
                } catch (IOException e) {
                    LOGGER.warn("Could not rename migrated config {}: {}", legacyFile, e.getMessage());
                }
                return migrated;
            }
        }
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                SmootherFontConfig loaded = GSON.fromJson(reader, SmootherFontConfig.class);
                if (loaded != null) {
                    loaded.clamp();
                    return loaded;
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to read {}, using defaults: {}", file, e.getMessage());
            }
        }
        SmootherFontConfig defaults = new SmootherFontConfig();
        defaults.save(configDir);
        return defaults;
    }

    public void save(Path configDir) {
        clamp();
        try {
            Path folder = configDir.resolve(CONFIG_SUBDIR);
            Files.createDirectories(folder);
            Path file = folder.resolve(CONFIG_FILE_NAME);
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to save {}", CONFIG_FILE_NAME, e);
        }
    }

    public void copyFrom(SmootherFontConfig other) {
        if (other == null) {
            return;
        }
        this.activeFontId = other.activeFontId;
        this.fontScale = other.fontScale;
        this.verticalOffset = other.verticalOffset;
        this.renderMode = other.renderMode;
        this.shadowStyle = other.shadowStyle;
        this.shadowOpacity = other.shadowOpacity;
        this.replaceDefault = other.replaceDefault;
        this.replaceUniform = other.replaceUniform;
        this.replaceAlt = other.replaceAlt;
        this.smoothWorldText = other.smoothWorldText;
        this.atlasSize = other.atlasSize;
        this.oversample = other.oversample;
        clamp();
    }
}
