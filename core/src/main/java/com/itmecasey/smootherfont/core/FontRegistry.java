package com.itmecasey.smootherfont.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Central registry of all 8 bundled font families plus any user-supplied fonts
 * placed in {@code config/smootherfont/fonts/}.
 */
public class FontRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger("SmootherFont");
    private static final String FONT_ASSET_ROOT = "/assets/smootherfont/fonts/";

    private final Map<String, FontFamily> families = new LinkedHashMap<>();

    public FontRegistry() {
        registerBundledFonts();
    }

    private void registerBundledFonts() {
        // 1. Minecraft Smooth (Default-inspired smooth vector font)
        register(new FontFamily(
                "minecraft_smooth",
                "Minecraft Smooth",
                FontFamily.Category.SANS_SERIF,
                "Smooth vector recreation of Minecraft's classic pixel font.",
                FONT_ASSET_ROOT + "minecraft_smooth_regular.ttf",
                null,
                null,
                null
        ));

        // 2. Sans-Serif (Neo-Grotesque)
        register(new FontFamily(
                "inter",
                "Inter",
                FontFamily.Category.SANS_SERIF,
                "Clean geometric sans-serif designed for crisp UI legibility.",
                FONT_ASSET_ROOT + "inter_regular.ttf",
                null,
                null,
                null
        ));

        // 3. Sans-Serif (Humanist)
        register(new FontFamily(
                "open_sans",
                "Open Sans",
                FontFamily.Category.SANS_SERIF,
                "Warm humanist sans-serif with open, friendly letterforms.",
                FONT_ASSET_ROOT + "open_sans_regular.ttf",
                null,
                null,
                null
        ));

        // 4. Rounded Sans-Serif
        register(new FontFamily(
                "nunito",
                "Nunito",
                FontFamily.Category.ROUNDED,
                "Well-balanced rounded sans-serif with soft terminals.",
                FONT_ASSET_ROOT + "nunito_regular.ttf",
                null,
                null,
                null
        ));

        // 5. Serif (Modern)
        register(new FontFamily(
                "noto_serif",
                "Noto Serif",
                FontFamily.Category.SERIF,
                "Balanced, high-contrast serif ideal for books, signs, and RPG UIs.",
                FONT_ASSET_ROOT + "noto_serif_regular.ttf",
                null,
                null,
                null
        ));

        // 6. Serif (Classical)
        register(new FontFamily(
                "eb_garamond",
                "EB Garamond",
                FontFamily.Category.SERIF,
                "Classical Renaissance serif with timeless literary character.",
                FONT_ASSET_ROOT + "eb_garamond_regular.ttf",
                null,
                null,
                null
        ));

        // 7. Slab Serif
        register(new FontFamily(
                "roboto_slab",
                "Roboto Slab",
                FontFamily.Category.SLAB_SERIF,
                "Sturdy geometric slab-serif that pairs naturally with Minecraft.",
                FONT_ASSET_ROOT + "roboto_slab_regular.ttf",
                null,
                null,
                null
        ));

        // 8. Monospace
        register(new FontFamily(
                "jetbrains_mono",
                "JetBrains Mono",
                FontFamily.Category.MONOSPACE,
                "Crisp monospace font for aligned numbers, F3 debug, and chat.",
                FONT_ASSET_ROOT + "jetbrains_mono_regular.ttf",
                null,
                FONT_ASSET_ROOT + "jetbrains_mono_italic.ttf",
                null
        ));
    }

    private void register(FontFamily family) {
        families.put(family.getId(), family);
    }

    /**
     * Scans {@code configDir/smootherfont/fonts} for user-added {@code .ttf} and {@code .otf} files.
     */
    public void scanCustomFonts(Path configDir) {
        Path customDir = configDir.resolve("smootherfont").resolve("fonts");
        try {
            Files.createDirectories(customDir);
        } catch (IOException e) {
            LOGGER.warn("Could not create custom fonts directory {}: {}", customDir, e.getMessage());
            return;
        }

        // Remove previously scanned custom entries before rescanning
        families.entrySet().removeIf(entry -> !entry.getValue().isBundled());

        try (Stream<Path> stream = Files.list(customDir)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
                        return name.endsWith(".ttf") || name.endsWith(".otf");
                    })
                    .sorted()
                    .forEach(path -> {
                        String fileName = path.getFileName().toString();
                        String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
                        String id = "custom_" + baseName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]+", "_");
                        String displayName = baseName.replace('_', ' ').replace('-', ' ');
                        register(new FontFamily(id, displayName, path));
                    });
        } catch (IOException e) {
            LOGGER.warn("Failed to scan custom fonts directory {}: {}", customDir, e.getMessage());
        }
    }

    public List<FontFamily> getAllFonts() {
        return Collections.unmodifiableList(new ArrayList<>(families.values()));
    }

    public FontFamily getFont(String id) {
        if (id != null && families.containsKey(id)) {
            return families.get(id);
        }
        return families.get("inter");
    }

    public FontFamily getActiveFont(SmootherFontConfig config) {
        return getFont(config != null ? config.activeFontId : "inter");
    }
}
