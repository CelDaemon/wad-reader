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


    public static Post read(ByteBuffer buffer) throws IOException {
        final var postBuffer = buffer.slice();
        final var offset = postBuffer.get(OFFSET_OFFSET);
        if (offset == OFFSET_TERMINATOR)
            return TERMINATOR;
        final var length = Byte.toUnsignedInt(postBuffer.get(LENGTH_OFFSET));
        postBuffer.position(postBuffer.position() + POST_SIZE);
        final var pixels = readPixels(buffer, length);
        buffer.position(buffer.position() + POST_SIZE + length + 1);
        return new Post(offset, pixels);
    }

    public static Post[] readChain(ReadableByteChannel channel) throws IOException {
        final var buffer = ByteBuffer.allocateDirect(10240);
        channel.read(buffer);
        buffer.flip();
        final var posts = new ArrayList<Post>();

        while (true) {
            final var post = read(buffer);
            if(post.offset == OFFSET_TERMINATOR)
                break;
            posts.add(post);
        }

        return posts.toArray(Post[]::new);
    }

    private static byte[] readPixels(ByteBuffer buffer, int length) throws IOException {
        final var pixelsBuffer = buffer.slice();
        final var pixels = new byte[length];
        pixelsBuffer.get(pixels);
        return pixels;
    }

    public byte getOffset() {
        return offset;
    }

    public byte[] getPixels() {
        return pixels.clone();
    }
}
