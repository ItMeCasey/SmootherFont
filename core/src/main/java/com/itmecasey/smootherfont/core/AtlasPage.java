package com.itmecasey.smootherfont.core;

/**
 * Shelf-based 2D rectangle packer for a single-channel (R8 / Alpha) glyph atlas page.
 * Tracks dirty bounds so GPU texture uploads only copy newly packed regions.
 */
public class AtlasPage {
    public record Region(int x, int y, int width, int height) {}

    private final int size;
    private final byte[] buffer;
    private final int padding;

    private int cursorX = 0;
    private int cursorY = 0;
    private int shelfHeight = 0;

    private boolean dirty = false;
    private int dirtyMinX = Integer.MAX_VALUE;
    private int dirtyMinY = Integer.MAX_VALUE;
    private int dirtyMaxX = 0;
    private int dirtyMaxY = 0;

    public AtlasPage(int size, int padding) {
        this.size = size;
        this.padding = padding;
        this.buffer = new byte[size * size];
    }

    public int getSize() {
        return size;
    }

    public byte[] getBuffer() {
        return buffer;
    }

    /**
     * Attempts to allocate and copy a glyph bitmap into this atlas page.
     *
     * @return the packed {@link Region}, or {@code null} if this page is full.
     */
    public Region pack(int width, int height, byte[] pixels) {
        if (width <= 0 || height <= 0) {
            return new Region(0, 0, 0, 0);
        }

        int paddedW = width + padding;
        int paddedH = height + padding;

        if (cursorX + paddedW > size) {
            cursorX = 0;
            cursorY += shelfHeight;
            shelfHeight = 0;
        }

        if (cursorY + paddedH > size) {
            return null; // Page is full
        }

        int dstX = cursorX;
        int dstY = cursorY;

        for (int row = 0; row < height; row++) {
            System.arraycopy(pixels, row * width, buffer, (dstY + row) * size + dstX, width);
        }

        cursorX += paddedW;
        if (paddedH > shelfHeight) {
            shelfHeight = paddedH;
        }

        dirty = true;
        dirtyMinX = Math.min(dirtyMinX, dstX);
        dirtyMinY = Math.min(dirtyMinY, dstY);
        dirtyMaxX = Math.max(dirtyMaxX, dstX + width);
        dirtyMaxY = Math.max(dirtyMaxY, dstY + height);

        return new Region(dstX, dstY, width, height);
    }

    public boolean isDirty() {
        return dirty;
    }

    public int getDirtyMinX() {
        return dirtyMinX;
    }

    public int getDirtyMinY() {
        return dirtyMinY;
    }

    public int getDirtyWidth() {
        return dirty ? (dirtyMaxX - dirtyMinX) : 0;
    }

    public int getDirtyHeight() {
        return dirty ? (dirtyMaxY - dirtyMinY) : 0;
    }

    public void clearDirty() {
        dirty = false;
        dirtyMinX = Integer.MAX_VALUE;
        dirtyMinY = Integer.MAX_VALUE;
        dirtyMaxX = 0;
        dirtyMaxY = 0;
    }
}
