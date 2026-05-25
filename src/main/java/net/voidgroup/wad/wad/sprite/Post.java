package net.voidgroup.wad.wad.sprite;

import java.io.EOFException;
import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.util.Arrays;
import java.util.Objects;

public final class Post {
    private static final StructLayout POST_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_BYTE.withName("offset"),
            ValueLayout.JAVA_BYTE.withName("length"),
            MemoryLayout.paddingLayout(1)
    );

    private static final int POST_SIZE = (int) POST_LAYOUT.byteSize();
    private static final int OFFSET_OFFSET = (int) POST_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("offset"));
    private static final int LENGTH_OFFSET = (int) POST_LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("length"));

    private static final byte OFFSET_TERMINATOR = (byte) 0xFF;
    private static final Post TERMINATOR = new Post(OFFSET_TERMINATOR, new byte[0]);

    private final byte offset;
    private final byte[] pixels;

    private Post(byte offset, byte[] pixels) {
        this.offset = offset;
        this.pixels = pixels;
    }


    public static Post read(ReadableByteChannel channel) throws IOException {
        final var buffer = ByteBuffer.allocate(POST_SIZE);
        final var readBytes = channel.read(buffer);
        if(readBytes < Byte.BYTES)
            throw new EOFException();
        final var offset = buffer.get(OFFSET_OFFSET);
        if(offset == OFFSET_TERMINATOR)
            return TERMINATOR;
        if(readBytes != POST_SIZE)
            throw new EOFException();
        final var length = buffer.get(LENGTH_OFFSET);
        final var pixels = readPixels(channel, length);
        return new Post(offset, pixels);
    }

    private static byte[] readPixels(ReadableByteChannel channel, byte length) throws IOException {
        final var buffer = ByteBuffer.allocate(length);
        if(channel.read(buffer) != length)
            throw new EOFException();
        buffer.rewind();
        final var pixels = new byte[length];
        buffer.get(pixels);
        return pixels;
    }
}
