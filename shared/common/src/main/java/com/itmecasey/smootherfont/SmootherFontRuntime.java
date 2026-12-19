package com.itmecasey.smootherfont;

import com.itmecasey.smootherfont.core.FontFamily;
import com.itmecasey.smootherfont.core.FontRegistry;
import com.itmecasey.smootherfont.core.SmootherFontConfig;
import com.itmecasey.smootherfont.core.TrueTypeFontFace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Shared client runtime holding the active configuration, font registry, and loaded TrueType faces.
 */
public final class SmootherFontRuntime {
    public static final String MOD_ID = "smootherfont";
    public static final Logger LOGGER = LoggerFactory.getLogger("SmootherFont");

    private static SmootherFontRuntime instance;

    private final Path configDir;
    private final FontRegistry registry;
    private final Consumer<SmootherFontConfig> configSaver;
    private SmootherFontConfig config;

    private TrueTypeFontFace regularFace;
    private TrueTypeFontFace boldFace;
    private TrueTypeFontFace italicFace;
    private TrueTypeFontFace boldItalicFace;

    private Runnable reloadListener;

    private SmootherFontRuntime(Path configDir, Consumer<SmootherFontConfig> configSaver) {
        this.configDir = configDir;
        this.registry = new FontRegistry();
        this.registry.scanCustomFonts(configDir);
        if (configSaver != null) {
            this.configSaver = configSaver;
            this.config = new SmootherFontConfig();
        } else {
            this.configSaver = cfg -> cfg.save(configDir);
            this.config = SmootherFontConfig.load(configDir);
        }
        loadActiveFaces();
    }

    public static synchronized void init(Path configDir) {
        init(configDir, null);
    }

    public static synchronized void init(Path configDir, Consumer<SmootherFontConfig> configSaver) {
        if (instance == null) {
            instance = new SmootherFontRuntime(configDir, configSaver);
            LOGGER.info("SmootherFont initialized with active font '{}'", instance.config.activeFontId);
        }
    }

    public static SmootherFontRuntime get() {
        if (instance == null) {
            throw new IllegalStateException("SmootherFontRuntime not initialized yet");
        }
        return instance;
    }

    public static boolean isInitialized() {
        return instance != null;
    }

    public Path getConfigDir() {
        return configDir;
    }

    public FontRegistry getRegistry() {
        return registry;
    }

    public SmootherFontConfig getConfig() {
        return config;
    }

    public void setReloadListener(Runnable reloadListener) {
        this.reloadListener = reloadListener;
    }

    public void saveAndReload() {
        config.clamp();
        configSaver.accept(config);
        registry.scanCustomFonts(configDir);
        loadActiveFaces();
        if (reloadListener != null) {
            reloadListener.run();
        }
    }

    public synchronized void applyExternalConfig(SmootherFontConfig updated) {
        this.config.copyFrom(updated);
        registry.scanCustomFonts(configDir);
        loadActiveFaces();
        if (reloadListener != null) {
            reloadListener.run();
        }
    }

    public synchronized void loadActiveFaces() {
        closeFaces();
        FontFamily family = registry.getActiveFont(config);
        try {
            if (family.isBundled()) {
                regularFace = TrueTypeFontFace.fromResource(family.getRegularResource());
                if (family.getBoldResource() != null) {
                    boldFace = TrueTypeFontFace.fromResource(family.getBoldResource());
                }
                if (family.getItalicResource() != null) {
                    italicFace = TrueTypeFontFace.fromResource(family.getItalicResource());
                }
                if (family.getBoldItalicResource() != null) {
                    boldItalicFace = TrueTypeFontFace.fromResource(family.getBoldItalicResource());
                }
            } else if (family.getExternalFile() != null) {
                regularFace = TrueTypeFontFace.fromFile(family.getExternalFile());
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load font family '{}', falling back to Inter", family.getId(), e);
            closeFaces();
            try {
                FontFamily fallback = registry.getFont("inter");
                regularFace = TrueTypeFontFace.fromResource(fallback.getRegularResource());
            } catch (Exception ignored) {
            }
        }
    }

    public TrueTypeFontFace getRegularFace() {
        return regularFace;
    }

    public TrueTypeFontFace getBoldFace() {
        return boldFace != null ? boldFace : regularFace;
    }

    public TrueTypeFontFace getItalicFace() {
        return italicFace != null ? italicFace : regularFace;
    }

    public TrueTypeFontFace getBoldItalicFace() {
        return boldItalicFace != null ? boldItalicFace : getBoldFace();
    }

    private void closeFaces() {
        closeQuietly(regularFace);
        closeQuietly(boldFace);
        closeQuietly(italicFace);
        closeQuietly(boldItalicFace);
        regularFace = null;
        boldFace = null;
        italicFace = null;
        boldItalicFace = null;
    }

    private static void closeQuietly(TrueTypeFontFace face) {
        if (face != null) {
            try {
                face.close();
            } catch (Exception ignored) {
            }
        }
    }
}
