package net.voidgroup.wad.wad.sprite;

import java.io.EOFException;
import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ReadableByteChannel;

public final class Post {
    private static final StructLayout POST_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_BYTE.withName("offset"),
            ValueLayout.JAVA_BYTE.withName("length"),
            MemoryLayout.paddingLayout(1)
    );

    private static final int POST_SIZE = (int) POST_LAYOUT.byteSize();
    private static final int OFFSET_OFFSET = (int) POST_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("offset"));
    private static final int LENGTH_OFFSET = (int) POST_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("length"));

    private byte offset;
    private byte length;


    public static Post read(ReadableByteChannel channel) throws IOException {
        final var buffer = ByteBuffer.allocate(POST_SIZE).order(ByteOrder.LITTLE_ENDIAN);
        if(channel.read(buffer) != POST_SIZE)
            throw new EOFException();
        final var offset = buffer.get(OFFSET_OFFSET);
        final var length = buffer.get(LENGTH_OFFSET);
        throw new UnsupportedOperationException();
    }
}
