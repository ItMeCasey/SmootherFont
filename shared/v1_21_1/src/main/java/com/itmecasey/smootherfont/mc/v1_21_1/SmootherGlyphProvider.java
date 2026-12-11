package com.itmecasey.smootherfont.mc.v1_21_1;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.itmecasey.smootherfont.core.SmootherFontConfig;
import com.itmecasey.smootherfont.core.TrueTypeFontFace;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

/**
 * High-DPI oversampled TrueType GlyphProvider for Minecraft 1.21.1.
 * Rasterizes glyphs via LWJGL STBTruetype and enables linear texture filtering for smooth scaling.
 */
public class SmootherGlyphProvider implements GlyphProvider {
    private static final float BASE_FONT_SIZE = 10.5f;

    private final TrueTypeFontFace face;
    private final float pixelHeight;
    private final float oversample;
    private final float verticalOffset;
    private final float ascentPx;
    private final Int2ObjectMap<GlyphInfo> glyphCache = new Int2ObjectOpenHashMap<>();
    private final IntSet supportedGlyphs = new IntOpenHashSet();

    public SmootherGlyphProvider(SmootherFontRuntime runtime) {
        SmootherFontConfig cfg = runtime.getConfig();
        this.face = runtime.getRegularFace();
        int guiScale = 2;
        try {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc != null && mc.getWindow() != null) {
                guiScale = (int) Math.max(1.0, mc.getWindow().getGuiScale());
            }
        } catch (Throwable ignored) {
        }
        this.oversample = Math.max(1.0f, Math.min(cfg.oversample, (float) guiScale));
        this.pixelHeight = BASE_FONT_SIZE * cfg.fontScale * this.oversample;
        this.verticalOffset = cfg.verticalOffset;
        this.ascentPx = this.face != null ? (this.face.getAscent(this.pixelHeight) / this.oversample) : 7.0f;

        if (this.face != null) {
            for (int cp = 32; cp < 0x2500; cp++) {
                if (this.face.hasGlyph(cp)) {
                    this.supportedGlyphs.add(cp);
                }
            }
        }
    }

    @Nullable
    @Override
    public GlyphInfo getGlyph(int codepoint) {
        if (face == null || !face.hasGlyph(codepoint)) {
            return null; // Fall back to vanilla GlyphProvider
        }
        return glyphCache.computeIfAbsent(codepoint, this::createGlyphInfo);
    }

    private GlyphInfo createGlyphInfo(int codepoint) {
        TrueTypeFontFace.RasterizedGlyph raster = face.rasterizeGlyph(
                codepoint,
                pixelHeight,
                false,
                0,
                (byte) 0,
                0.0f
        );

        float advance = Math.max(1.0f, raster.advanceWidth() / oversample);
        if (raster.width() <= 0 || raster.height() <= 0) {
            return (GlyphInfo.SpaceGlyphInfo) () -> advance;
        }

        return new SmootherGlyph(raster, advance, oversample, ascentPx, verticalOffset);
    }

    @Override
    public IntSet getSupportedGlyphs() {
        return supportedGlyphs;
    }

    @Override
    public void close() {
        glyphCache.clear();
    }

    private static class SmootherGlyph implements GlyphInfo {
        private final TrueTypeFontFace.RasterizedGlyph raster;
        private final float advance;
        private final float oversample;
        private final float ascent;
        private final float verticalOffset;

        SmootherGlyph(TrueTypeFontFace.RasterizedGlyph raster, float advance, float oversample, float ascent, float verticalOffset) {
            this.raster = raster;
            this.advance = advance;
            this.oversample = oversample;
            this.ascent = ascent;
            this.verticalOffset = verticalOffset;
        }

        @Override
        public float getAdvance() {
            return advance;
        }

        @Override
        public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> baker) {
            return baker.apply(new SheetGlyphInfo() {
                @Override
                public int getPixelWidth() {
                    return raster.width();
                }

                @Override
                public int getPixelHeight() {
                    return raster.height();
                }

                @Override
                public void upload(int x, int y) {
                    try (NativeImage image = new NativeImage(NativeImage.Format.LUMINANCE, raster.width(), raster.height(), false)) {
                        byte[] pixels = raster.pixels();
                        for (int py = 0; py < raster.height(); py++) {
                            for (int px = 0; px < raster.width(); px++) {
                                int raw = pixels[py * raster.width() + px] & 0xFF;
                                if (raw > 0 && raw < 255) {
                                    raw = (int) Math.round(Math.pow(raw / 255.0, 0.78) * 255.0);
                                }
                                image.setPixelLuminance(px, py, (byte) raw);
                            }
                        }
                        // blur = true enables GL_LINEAR filtering for smooth scaling at any UI/world size
                        image.upload(0, x, y, 0, 0, raster.width(), raster.height(), true, false, false, false);
                    }
                }

                @Override
                public boolean isColored() {
                    return false;
                }

                @Override
                public float getOversample() {
                    return oversample;
                }

                @Override
                public float getBearingLeft() {
                    return raster.xOffset() / oversample;
                }

                @Override
                public float getBearingTop() {
                    return -(raster.yOffset() / oversample) + verticalOffset;
                }
            });
        }
    }
}
