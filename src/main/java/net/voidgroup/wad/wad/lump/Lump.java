package net.voidgroup.wad.wad.lump;

import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ByteChannel;
import java.nio.charset.StandardCharsets;

public record Lump(int dataOffset, int size, String name) {
    private static final int MAX_NAME_LENGTH = 8;
    private static final StructLayout LUMP_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT.withName("offset"),
            ValueLayout.JAVA_INT.withName("size"),
            MemoryLayout.sequenceLayout(MAX_NAME_LENGTH, ValueLayout.JAVA_BYTE).withName("name")
    );
    private static final int LUMP_SIZE = (int) LUMP_LAYOUT.byteSize();
    private static final int OFFSET_OFFSET = (int) LUMP_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("offset"));
    private static final int SIZE_OFFSET = (int) LUMP_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("size"));
    private static final int NAME_OFFSET = (int) LUMP_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("name"));
    public static Lump read(ByteChannel channel) throws IOException {
        final var buffer = ByteBuffer.allocate(LUMP_SIZE).order(ByteOrder.LITTLE_ENDIAN);
        channel.read(buffer);
        final var dataOffset = buffer.getInt(OFFSET_OFFSET);
        final var size = buffer.getInt(SIZE_OFFSET);
        final var nameBuffer = buffer.slice(NAME_OFFSET, MAX_NAME_LENGTH);
        return new Lump(dataOffset, size, toString(nameBuffer));
    }

    private static String toString(ByteBuffer buffer) {
        while (buffer.hasRemaining()) {
            if(buffer.get() == '\0') {
                buffer.position(buffer.position() - 1);
                break;
            }
        }
        buffer.flip();
        return StandardCharsets.US_ASCII.decode(buffer).toString();
    }
}
