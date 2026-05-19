package net.voidgroup.wad.wad.lump;

import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ByteChannel;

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
        final var nameBytes = new byte[MAX_NAME_LENGTH];
        buffer.get(NAME_OFFSET, nameBytes);
        return new Lump(dataOffset, size, toString(nameBytes));
    }

    private static String toString(byte[] array) {
        for (var i = 0; i < array.length; i++) {
            if(array[i] == '\0')
                return new String(array, 0, i);
        }
        return new String(array);
    }
}
