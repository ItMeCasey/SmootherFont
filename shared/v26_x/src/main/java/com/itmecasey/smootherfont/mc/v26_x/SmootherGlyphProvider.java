package com.itmecasey.smootherfont.mc.v26_x;

import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.UnbakedGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.itmecasey.smootherfont.core.SmootherFontConfig;
import com.itmecasey.smootherfont.core.TrueTypeFontFace;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.jetbrains.annotations.Nullable;

/**
 * High-DPI oversampled TrueType GlyphProvider for Minecraft 26.1.2, 26.2, and 26.3.
 */
public class SmootherGlyphProvider implements GlyphProvider {
    private static final float BASE_FONT_SIZE = 10.5f;

    private final TrueTypeFontFace face;
    private final float pixelHeight;
    private final float oversample;
    private final float verticalOffset;
    private final float ascentPx;
    private final Int2ObjectMap<UnbakedGlyph> glyphCache = new Int2ObjectOpenHashMap<>();
    private final IntSet supportedGlyphs = new IntOpenHashSet();

    public SmootherGlyphProvider(SmootherFontRuntime runtime) {
        SmootherFontConfig cfg = runtime.getConfig();
        this.face = runtime.getRegularFace();
        int guiScale = 2;
        try {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc != null && mc.getWindow() != null) {
                guiScale = Math.max(1, mc.getWindow().getGuiScale());
            }
        } catch (Throwable ignored) {
        }
        // Match rasterization density to actual display scale (capped by cfg.oversample) so 1 atlas texel ~= 1 physical pixel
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
    public UnbakedGlyph getGlyph(int codepoint) {
        if (face == null || !face.hasGlyph(codepoint)) {
            return null; // Fall back to vanilla GlyphProvider
        }
        return glyphCache.computeIfAbsent(codepoint, this::createUnbakedGlyph);
    }

    private UnbakedGlyph createUnbakedGlyph(int codepoint) {
        TrueTypeFontFace.RasterizedGlyph raster = face.rasterizeGlyph(
                codepoint,
                pixelHeight,
                false,
                0,
                (byte) 0,
                0.0f
        );

        float advance = Math.max(1.0f, raster.advanceWidth() / oversample);
        return new SmootherUnbakedGlyph(raster, advance, oversample, ascentPx, verticalOffset);
    }

    @Override
    public IntSet getSupportedGlyphs() {
        return supportedGlyphs;
    }

    @Override
    public void close() {
        glyphCache.clear();
    }

    private static class SmootherUnbakedGlyph implements UnbakedGlyph {
        private final TrueTypeFontFace.RasterizedGlyph raster;
        private final GlyphInfo info;
        private final float oversample;
        private final float ascent;
        private final float verticalOffset;

        SmootherUnbakedGlyph(TrueTypeFontFace.RasterizedGlyph raster, float advance, float oversample, float ascent, float verticalOffset) {
            this.raster = raster;
            this.info = GlyphInfo.simple(advance);
            this.oversample = oversample;
            this.ascent = ascent;
            this.verticalOffset = verticalOffset;
        }

        @Override
        public GlyphInfo info() {
            return info;
        }

        @Override
        public BakedGlyph bake(UnbakedGlyph.Stitcher stitcher) {
            final int w = Math.max(1, raster.width());
            final int h = Math.max(1, raster.height());
            final boolean isEmpty = raster.width() <= 0 || raster.height() <= 0;

            return stitcher.stitch(info, new GlyphBitmap() {
                @Override
                public int getPixelWidth() {
                    return w;
                }

                @Override
                public int getPixelHeight() {
                    return h;
                }

                @Override
                public void upload(int x, int y, GpuTexture texture) {
                    try (NativeImage image = new NativeImage(NativeImage.Format.LUMINANCE, w, h, false)) {
                        long ptr = image.getPointer();
                        if (isEmpty) {
                            org.lwjgl.system.MemoryUtil.memPutByte(ptr, (byte) 0);
                        } else {
                            byte[] pixels = raster.pixels();
                            for (int i = 0; i < pixels.length; i++) {
                                int raw = pixels[i] & 0xFF;
                                if (raw > 0 && raw < 255) {
                                    raw = (int) Math.round(Math.pow(raw / 255.0, 0.78) * 255.0);
                                }
                                org.lwjgl.system.MemoryUtil.memPutByte(ptr + i, (byte) raw);
                            }
                        }
                        RenderSystem.getDevice().createCommandEncoder().writeToTexture(
                                texture, image, 0, 0, x, y, w, h, 0, 0
                        );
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
                    return isEmpty ? 0.0f : (raster.xOffset() / oversample);
                }

                @Override
                public float getBearingTop() {
                    return isEmpty ? 0.0f : (-(raster.yOffset() / oversample) + verticalOffset);
                }
            });
        }
    }
}
