package com.itmecasey.smootherfont.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoreEngineTest {
    @Test
    void allEightBundledFontsLoadAndRasterize() throws Exception {
        FontRegistry registry = new FontRegistry();
        List<FontFamily> fonts = registry.getAllFonts();
        assertEquals(8, fonts.size(), "Expected 8 bundled font families");

        boolean hasSansSerif = fonts.stream().anyMatch(f -> f.getCategory() == FontFamily.Category.SANS_SERIF);
        boolean hasSerif = fonts.stream().anyMatch(f -> f.getCategory() == FontFamily.Category.SERIF);
        assertTrue(hasSansSerif, "Must include at least one sans-serif font");
        assertTrue(hasSerif, "Must include at least one serif font");

        AtlasPage sdfAtlas = new AtlasPage(1024, 2);
        for (FontFamily family : fonts) {
            System.out.println("Testing font: " + family.getId());
            try (TrueTypeFontFace face = TrueTypeFontFace.fromResource(family.getRegularResource())) {
                assertTrue(face.hasGlyph('A'), family.getId() + " missing 'A'");
                assertTrue(face.hasGlyph('g'), family.getId() + " missing 'g'");

                System.out.println("  SDF rasterize...");
                TrueTypeFontFace.RasterizedGlyph sdfGlyph = face.rasterizeGlyph(
                        'A', 32.0f, true, 4, (byte) 128, 16.0f
                );
                assertTrue(sdfGlyph.width() > 0 && sdfGlyph.height() > 0, "SDF glyph empty for " + family.getId());
                assertTrue(sdfGlyph.advanceWidth() > 0, "Advance width should be > 0 for " + family.getId());
                assertTrue(sdfGlyph.isSdf());

                AtlasPage.Region region = sdfAtlas.pack(sdfGlyph.width(), sdfGlyph.height(), sdfGlyph.pixels());
                assertNotNull(region, "Atlas should pack glyph for " + family.getId());

                System.out.println("  Bitmap rasterize...");
                TrueTypeFontFace.RasterizedGlyph bitmapGlyph = face.rasterizeGlyph(
                        'g', 32.0f, false, 0, (byte) 0, 0.0f
                );
                assertTrue(bitmapGlyph.width() > 0 && bitmapGlyph.height() > 0, "Bitmap glyph empty for " + family.getId());
                assertFalse(bitmapGlyph.isSdf());
            }
            System.out.println("  Done: " + family.getId());
        }
        assertTrue(sdfAtlas.isDirty());
        assertTrue(sdfAtlas.getDirtyWidth() > 0 && sdfAtlas.getDirtyHeight() > 0);
    }

    @Test
    void configSavesLoadsAndClamps(@TempDir Path tempDir) {
        SmootherFontConfig cfg = new SmootherFontConfig();
        cfg.activeFontId = "noto_serif";
        cfg.fontScale = 5.0f; // Out of bounds
        cfg.verticalOffset = -10.0f; // Out of bounds
        cfg.save(tempDir);

        assertTrue(Files.exists(tempDir.resolve("smootherfont.json")));

        SmootherFontConfig loaded = SmootherFontConfig.load(tempDir);
        assertEquals("noto_serif", loaded.activeFontId);
        assertEquals(1.50f, loaded.fontScale, 0.001f);
        assertEquals(-2.0f, loaded.verticalOffset, 0.001f);
    }

    @Test
    void customFontsAreDiscovered(@TempDir Path tempDir) throws Exception {
        Path fontsDir = tempDir.resolve("smootherfont").resolve("fonts");
        Files.createDirectories(fontsDir);
        Files.write(fontsDir.resolve("My_Custom_Font.ttf"), new byte[]{1, 2, 3});

        FontRegistry registry = new FontRegistry();
        registry.scanCustomFonts(tempDir);

        assertEquals(9, registry.getAllFonts().size());
        FontFamily custom = registry.getFont("custom_my_custom_font");
        assertNotNull(custom);
        assertEquals(FontFamily.Category.CUSTOM, custom.getCategory());
        assertFalse(custom.isBundled());
    }
}
