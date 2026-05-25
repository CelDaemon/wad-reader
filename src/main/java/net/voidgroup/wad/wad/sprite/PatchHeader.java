package net.voidgroup.wad.wad.sprite;

import java.io.EOFException;
import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ReadableByteChannel;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class PatchHeader {
    private static final StructLayout HEADER_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_SHORT.withName("width"),
            ValueLayout.JAVA_SHORT.withName("height"),
            ValueLayout.JAVA_SHORT.withName("offsetX"),
            ValueLayout.JAVA_SHORT.withName("offsetY")
    );

    private static final int HEADER_SIZE = (int) HEADER_LAYOUT.byteSize();

    private static final int WIDTH_OFFSET = (int) HEADER_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("width"));
    private static final int HEIGHT_OFFSET = (int) HEADER_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("height"));
    private static final int OFFSET_X_OFFSET = (int) HEADER_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("offsetX"));
    private static final int OFFSET_Y_OFFSET = (int) HEADER_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("offsetY"));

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

    public static PatchHeader read(ReadableByteChannel channel) throws IOException {
        final var buffer = ByteBuffer.allocate(HEADER_SIZE).order(ByteOrder.LITTLE_ENDIAN);
        if(channel.read(buffer) != HEADER_SIZE)
            throw new EOFException();
        final var width = buffer.getShort(WIDTH_OFFSET);
        final var height = buffer.getShort(HEIGHT_OFFSET);
        final var offsetX = buffer.getShort(OFFSET_X_OFFSET);
        final var offsetY = buffer.getShort(OFFSET_Y_OFFSET);
        final var columnOffsets = readColumnOffsets(channel, width);
        return new PatchHeader(width, height, offsetX, offsetY, columnOffsets);
    }

    private static int[] readColumnOffsets(ReadableByteChannel channel, int width) throws IOException {
        final var capacity = Integer.BYTES * width;
        final var buffer = ByteBuffer.allocate(capacity).order(ByteOrder.LITTLE_ENDIAN);
        if(channel.read(buffer) != capacity)
            throw new EOFException();
        buffer.rewind();
        final var columns = new int[width];
        buffer.asIntBuffer().get(0, columns);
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
