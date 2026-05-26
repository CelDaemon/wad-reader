package net.voidgroup.wad.wad.sprite;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Objects;

public final class PatchHeader {
    private final int width;
    private final int height;
    private final int offsetX;
    private final int offsetY;
    private final int[] columns;

    public PatchHeader(int width, int height, int offsetX, int offsetY, int[] columns) {
        this.width = width;
        this.height = height;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.columns = columns;
    }

    public static PatchHeader read(ByteBuffer buffer) throws IOException {
        final var width = buffer.getShort();
        final var height = buffer.getShort();
        final var offsetX = buffer.getShort();
        final var offsetY = buffer.getShort();
        final var columnOffsets = readColumnOffsets(buffer, width);
        return new PatchHeader(width, height, offsetX, offsetY, columnOffsets);
    }

    private static int[] readColumnOffsets(ByteBuffer buffer, int width) {
        final var columns = new int[width];
        buffer.asIntBuffer().get(columns);
        return columns;
    }

    @Override
    public int hashCode() {
        return Objects.hash(width, height, offsetX, offsetY, Arrays.hashCode(columns));
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PatchHeader that)) return false;
        return width == that.width
                && height == that.height
                && offsetX == that.offsetX
                && offsetY == that.offsetY
                && Arrays.equals(columns, that.columns);
    }

    public int[] getColumns() {
        return columns.clone();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
