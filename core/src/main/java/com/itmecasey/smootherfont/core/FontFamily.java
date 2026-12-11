package com.itmecasey.smootherfont.core;

import java.nio.file.Path;

/**
 * Describes a font family (either bundled inside the mod JAR or loaded from the user's config folder).
 */
public class FontFamily {
    public enum Category {
        SANS_SERIF("Sans-Serif"),
        ROUNDED("Rounded Sans"),
        SERIF("Serif"),
        SLAB_SERIF("Slab Serif"),
        MONOSPACE("Monospace"),
        CUSTOM("Custom");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final String id;
    private final String displayName;
    private final Category category;
    private final String description;
    private final boolean bundled;
    private final String regularResource;
    private final String boldResource;
    private final String italicResource;
    private final String boldItalicResource;
    private final Path externalFile;

    public FontFamily(
            String id,
            String displayName,
            Category category,
            String description,
            String regularResource,
            String boldResource,
            String italicResource,
            String boldItalicResource
    ) {
        this.id = id;
        this.displayName = displayName;
        this.category = category;
        this.description = description;
        this.bundled = true;
        this.regularResource = regularResource;
        this.boldResource = boldResource;
        this.italicResource = italicResource;
        this.boldItalicResource = boldItalicResource;
        this.externalFile = null;
    }

    public FontFamily(String id, String displayName, Path externalFile) {
        this.id = id;
        this.displayName = displayName;
        this.category = Category.CUSTOM;
        this.description = "User-installed font (" + externalFile.getFileName() + ")";
        this.bundled = false;
        this.regularResource = null;
        this.boldResource = null;
        this.italicResource = null;
        this.boldItalicResource = null;
        this.externalFile = externalFile;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Category getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public boolean isBundled() {
        return bundled;
    }

    public String getRegularResource() {
        return regularResource;
    }

    public String getBoldResource() {
        return boldResource;
    }

    public String getItalicResource() {
        return italicResource;
    }

    public String getBoldItalicResource() {
        return boldItalicResource;
    }

    public Path getExternalFile() {
        return externalFile;
    }
}
