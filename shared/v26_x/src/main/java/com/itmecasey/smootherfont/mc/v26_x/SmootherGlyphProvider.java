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
    private final float boldOffset;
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
        this.boldOffset = this.face != null ? this.face.estimateBoldOffset(BASE_FONT_SIZE * cfg.fontScale) : 0.5f;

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
        return new SmootherUnbakedGlyph(raster, advance, oversample, ascentPx, verticalOffset, boldOffset);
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

        SmootherUnbakedGlyph(TrueTypeFontFace.RasterizedGlyph raster, float advance, float oversample, float ascent, float verticalOffset, float boldOffset) {
            this.raster = raster;
            this.info = new GlyphInfo() {
                @Override
                public float getAdvance() {
                    return advance;
                }

                @Override
                public float getBoldOffset() {
                    return boldOffset;
                }
            };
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
            final boolean isEmpty = raster.width() <= 0 || raster.height() <= 0;
            final int pad = isEmpty ? 0 : 1;
            final int rw = raster.width();
            final int rh = raster.height();
            final int pw = isEmpty ? 1 : rw + pad * 2;
            final int ph = isEmpty ? 1 : rh + pad * 2;

            return stitcher.stitch(info, new GlyphBitmap() {
                @Override
                public int getPixelWidth() {
                    return pw;
                }

                @Override
                public int getPixelHeight() {
                    return ph;
                }

                @Override
                public void upload(int x, int y, GpuTexture texture) {
                    try (NativeImage image = new NativeImage(NativeImage.Format.RGBA, pw, ph, false)) {
                        long ptr = image.getPointer();
                        int totalPixels = pw * ph;
                        for (int i = 0; i < totalPixels; i++) {
                            long off = ptr + (i * 4L);
                            org.lwjgl.system.MemoryUtil.memPutByte(off, (byte) 0xFF);
                            org.lwjgl.system.MemoryUtil.memPutByte(off + 1, (byte) 0xFF);
                            org.lwjgl.system.MemoryUtil.memPutByte(off + 2, (byte) 0xFF);
                            org.lwjgl.system.MemoryUtil.memPutByte(off + 3, (byte) 0);
                        }
                        if (!isEmpty) {
                            byte[] pixels = raster.pixels();
                            for (int gy = 0; gy < rh; gy++) {
                                for (int gx = 0; gx < rw; gx++) {
                                    int alpha = pixels[gy * rw + gx] & 0xFF;
                                    long off = ptr + (((gy + pad) * pw + (gx + pad)) * 4L);
                                    org.lwjgl.system.MemoryUtil.memPutByte(off + 3, (byte) alpha);
                                }
                            }
                        }
                        RenderSystem.getDevice().createCommandEncoder().writeToTexture(
                                texture, image, 0, 0, x, y, pw, ph, 0, 0
                        );
                    }
                }

                @Override
                public boolean isColored() {
                    return true;
                }

                @Override
                public float getOversample() {
                    return oversample;
                }

                @Override
                public float getBearingLeft() {
                    return isEmpty ? 0.0f : ((raster.xOffset() - pad) / oversample);
                }

                @Override
                public float getBearingTop() {
                    return isEmpty ? 0.0f : ((-(raster.yOffset() - pad) / oversample) + verticalOffset);
                }
            });
        }
    }
}
