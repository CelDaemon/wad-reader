package net.voidgroup.wad.wad.sprite;

import java.io.EOFException;
import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.util.*;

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
        if (readBytes < Byte.BYTES)
            throw new EOFException();
        final var offset = buffer.get(OFFSET_OFFSET);
        if (offset == OFFSET_TERMINATOR)
            return TERMINATOR;
        if (readBytes != POST_SIZE)
            throw new EOFException();
        final var length = buffer.get(LENGTH_OFFSET);
        final var pixels = readPixels(channel, Byte.toUnsignedInt(length));
        return new Post(offset, pixels);
    }

    public static Post[] readChain(ReadableByteChannel channel) throws IOException {
        final var posts = new ArrayList<Post>();

        while (true) {
            final var post = read(channel);
            if(post.offset == OFFSET_TERMINATOR)
                break;
            posts.add(post);
        }

        return posts.toArray(Post[]::new);
    }

    private static byte[] readPixels(ReadableByteChannel channel, int length) throws IOException {
        // Read one additional byte of padding
        final var bufferLength = length + 1;
        final var buffer = ByteBuffer.allocate(bufferLength);
        if (channel.read(buffer) != bufferLength)
            throw new EOFException();
        buffer.rewind();
        final var pixels = new byte[length];
        buffer.get(pixels);
        return pixels;
    }

    public byte getOffset() {
        return offset;
    }

    public byte[] getPixels() {
        return pixels.clone();
    }
}
