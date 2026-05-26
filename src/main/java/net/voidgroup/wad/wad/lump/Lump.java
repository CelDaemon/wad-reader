package net.voidgroup.wad.wad.lump;

import net.voidgroup.wad.wad.Header;

import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public record Lump(int dataOffset, int size, String name) {
    private static final int MAX_NAME_LENGTH = 8;
    private static final StructLayout LUMP_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT.withName("offset"),
            ValueLayout.JAVA_INT.withName("size"),
            MemoryLayout.sequenceLayout(MAX_NAME_LENGTH, ValueLayout.JAVA_BYTE).withName("name")
    );
    private static final int LUMP_SIZE = (int) LUMP_LAYOUT.byteSize();
    private static Lump read(ByteBuffer buffer) {
        final var dataOffset = buffer.getInt();
        final var size = buffer.getInt();
        final var name = new byte[8];
        buffer.get(name);
        return new Lump(dataOffset, size, toString(ByteBuffer.wrap(name)));
    }

    public static List<Lump> readDirectory(SeekableByteChannel channel, Header header) throws IOException {
        channel.position(header.directoryOffset());
        final var count = header.lumpCount();

        final var buffer = ByteBuffer.allocate(count * LUMP_SIZE).order(ByteOrder.LITTLE_ENDIAN);
        channel.read(buffer);
        buffer.flip();

        final var list = new ArrayList<Lump>(count);

        for (int i = 0; i < count; i++) {
            list.add(read(buffer));
        }

        return list;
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
