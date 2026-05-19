package net.voidgroup.wad.wad.picture;

import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ReadableByteChannel;
import java.util.Arrays;
import java.util.List;

public record PatchHeader(int width, int height, int offsetX, int offsetY, List<Integer> columns) {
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

    public static PatchHeader read(ReadableByteChannel channel) throws IOException {
        final var buffer = ByteBuffer.allocate(HEADER_SIZE).order(ByteOrder.LITTLE_ENDIAN);
        channel.read(buffer);
        final var width = buffer.getShort(WIDTH_OFFSET);
        final var height = buffer.getShort(HEIGHT_OFFSET);
        final var offsetX = buffer.getShort(OFFSET_X_OFFSET);
        final var offsetY = buffer.getShort(OFFSET_Y_OFFSET);
        final var columnOffsets = readColumnOffsets(channel, width);
        return new PatchHeader(width, height, offsetX, offsetY, Arrays.stream(columnOffsets).boxed().toList());
    }

    private static int[] readColumnOffsets(ReadableByteChannel channel, int width) throws IOException {
        final var buffer = ByteBuffer.allocate(Integer.BYTES * width).order(ByteOrder.LITTLE_ENDIAN);
        channel.read(buffer);
        buffer.rewind();
        final var columns = new int[width];
        buffer.asIntBuffer().get(0, columns);
        return columns;
    }
}
