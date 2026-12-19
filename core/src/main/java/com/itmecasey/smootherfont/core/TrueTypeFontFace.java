package com.itmecasey.smootherfont.core;

import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Wraps an LWJGL {@link STBTTFontinfo} instance for a single TTF/OTF font file,
 * supporting both Signed Distance Field (SDF) and high-DPI oversampled rasterization.
 */
public class TrueTypeFontFace implements AutoCloseable {
    public record RasterizedGlyph(
            int width,
            int height,
            int xOffset,
            int yOffset,
            float advanceWidth,
            byte[] pixels,
            boolean isSdf
    ) {}

    private final ByteBuffer fontData;
    private final STBTTFontinfo fontInfo;
    private final int ascent;
    private final int descent;
    private final int lineGap;

    private TrueTypeFontFace(ByteBuffer fontData) {
        this.fontData = fontData;
        this.fontInfo = STBTTFontinfo.malloc();
        if (!STBTruetype.stbtt_InitFont(this.fontInfo, this.fontData)) {
            this.fontInfo.free();
            MemoryUtil.memFree(this.fontData);
            throw new IllegalStateException("Failed to initialize TrueType font data");
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer pAscent = stack.mallocInt(1);
            IntBuffer pDescent = stack.mallocInt(1);
            IntBuffer pLineGap = stack.mallocInt(1);
            STBTruetype.stbtt_GetFontVMetrics(this.fontInfo, pAscent, pDescent, pLineGap);
            this.ascent = pAscent.get(0);
            this.descent = pDescent.get(0);
            this.lineGap = pLineGap.get(0);
        }
    }

    public static TrueTypeFontFace fromResource(String resourcePath) throws IOException {
        try (InputStream in = TrueTypeFontFace.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Bundled font resource not found: " + resourcePath);
            }
            byte[] bytes = in.readAllBytes();
            ByteBuffer buffer = MemoryUtil.memAlloc(bytes.length);
            buffer.put(bytes).flip();
            return new TrueTypeFontFace(buffer);
        }
    }

    public static TrueTypeFontFace fromFile(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        ByteBuffer buffer = MemoryUtil.memAlloc(bytes.length);
        buffer.put(bytes).flip();
        return new TrueTypeFontFace(buffer);
    }

    public boolean hasGlyph(int codepoint) {
        return STBTruetype.stbtt_FindGlyphIndex(fontInfo, codepoint) != 0;
    }

    public float getScaleForPixelHeight(float pixelHeight) {
        return STBTruetype.stbtt_ScaleForPixelHeight(fontInfo, pixelHeight);
    }

    public float getAscent(float pixelHeight) {
        return ascent * getScaleForPixelHeight(pixelHeight);
    }

    public float getDescent(float pixelHeight) {
        return descent * getScaleForPixelHeight(pixelHeight);
    }

    public float getLineGap(float pixelHeight) {
        return lineGap * getScaleForPixelHeight(pixelHeight);
    }

    public float getKernAdvance(int cp1, int cp2, float pixelHeight) {
        int kern = STBTruetype.stbtt_GetCodepointKernAdvance(fontInfo, cp1, cp2);
        return kern * getScaleForPixelHeight(pixelHeight);
    }

    /**
     * Rasterizes a single codepoint into either an SDF bitmap or a high-DPI alpha bitmap.
     *
     * @return null if the codepoint has no outline (e.g., space) â€” caller still gets advanceWidth via {@link #getAdvanceWidth(int, float)}.
     */
    public RasterizedGlyph rasterizeGlyph(
            int codepoint,
            float pixelHeight,
            boolean sdf,
            int sdfPadding,
            byte sdfOnEdge,
            float sdfPixelDistScale
    ) {
        float scale = getScaleForPixelHeight(pixelHeight);
        float advanceWidth = getAdvanceWidth(codepoint, pixelHeight);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer pW = stack.mallocInt(1);
            IntBuffer pH = stack.mallocInt(1);
            IntBuffer pXOff = stack.mallocInt(1);
            IntBuffer pYOff = stack.mallocInt(1);

            ByteBuffer bitmap;
            if (sdf) {
                bitmap = STBTruetype.stbtt_GetCodepointSDF(
                        fontInfo, scale, codepoint, sdfPadding, sdfOnEdge, sdfPixelDistScale,
                        pW, pH, pXOff, pYOff
                );
            } else {
                bitmap = STBTruetype.stbtt_GetCodepointBitmapSubpixel(
                        fontInfo, scale, scale, 0.0f, 0.0f, codepoint,
                        pW, pH, pXOff, pYOff
                );
            }

            if (bitmap == null) {
                return new RasterizedGlyph(0, 0, 0, 0, advanceWidth, new byte[0], sdf);
            }

            int w = pW.get(0);
            int h = pH.get(0);
            int xOff = pXOff.get(0);
            int yOff = pYOff.get(0);

            byte[] pixels = new byte[w * h];
            bitmap.get(pixels);

            MemoryUtil.memFree(bitmap);

            return new RasterizedGlyph(w, h, xOff, yOff, advanceWidth, pixels, sdf);
        }
    }

    public float getAdvanceWidth(int codepoint, float pixelHeight) {
        float scale = getScaleForPixelHeight(pixelHeight);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer pAdv = stack.mallocInt(1);
            IntBuffer pLsb = stack.mallocInt(1);
            STBTruetype.stbtt_GetCodepointHMetrics(fontInfo, codepoint, pAdv, pLsb);
            return pAdv.get(0) * scale;
        }
    }

    /**
     * Estimates a Minecraft bold horizontal offset (in GUI pixels) proportional to the font's
     * vertical stem width so double-drawn bold glyphs overlap solidly instead of rendering hollow.
     */
    public float estimateBoldOffset(float basePixelHeight) {
        final float refOversample = 8.0f;
        int probe = hasGlyph('H') ? 'H' : (hasGlyph('I') ? 'I' : (hasGlyph('l') ? 'l' : 0));
        if (probe == 0) {
            return 0.5f;
        }
        RasterizedGlyph glyph = rasterizeGlyph(probe, basePixelHeight * refOversample, false, 0, (byte) 0, 0.0f);
        int w = glyph.width();
        int h = glyph.height();
        if (w <= 0 || h <= 0) {
            return 0.5f;
        }
        byte[] pixels = glyph.pixels();
        int y1 = Math.min(h - 1, Math.max(0, (int) (h * 0.30f)));
        int y2 = Math.min(h - 1, Math.max(0, (int) (h * 0.70f)));
        int run1 = measureFirstHorizontalRun(pixels, w, y1);
        int run2 = measureFirstHorizontalRun(pixels, w, y2);
        int minRun;
        if (run1 > 0 && run2 > 0) {
            minRun = Math.min(run1, run2);
        } else {
            minRun = Math.max(run1, run2);
        }
        if (minRun <= 0) {
            return 0.5f;
        }
        float stemGuiPx = minRun / refOversample;
        return Math.max(0.25f, Math.min(0.65f, stemGuiPx * 0.65f));
    }

    private static int measureFirstHorizontalRun(byte[] pixels, int width, int row) {
        int offset = row * width;
        int run = 0;
        boolean inRun = false;
        for (int x = 0; x < width; x++) {
            int alpha = pixels[offset + x] & 0xFF;
            if (alpha >= 128) {
                inRun = true;
                run++;
            } else if (inRun) {
                break;
            }
        }
        return run;
    }

    @Override
    public void close() {
        fontInfo.free();
        MemoryUtil.memFree(fontData);
    }
}
