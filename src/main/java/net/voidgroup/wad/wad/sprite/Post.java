package net.voidgroup.wad.wad.sprite;

import java.nio.ByteBuffer;
import java.util.ArrayList;

public final class Post {

    private static final byte OFFSET_TERMINATOR = (byte) 0xFF;
    private static final Post TERMINATOR = new Post(OFFSET_TERMINATOR, new byte[0]);

    private final byte offset;
    private final byte[] pixels;

    private Post(byte offset, byte[] pixels) {
        this.offset = offset;
        this.pixels = pixels;
    }


    public static Post read(ByteBuffer buffer) {
        final var offset = buffer.get();
        if (offset == OFFSET_TERMINATOR)
            return TERMINATOR;
        final var length = Byte.toUnsignedInt(buffer.get());
        buffer.get();
        final var pixels = readPixels(buffer, length);
        buffer.get();
        return new Post(offset, pixels);
    }

    public static Post[] readChain(ByteBuffer buffer) {
        final var posts = new ArrayList<Post>();

        while (true) {
            final var post = read(buffer);
            if(post.offset == OFFSET_TERMINATOR)
                break;
            posts.add(post);
        }

        return posts.toArray(Post[]::new);
    }

    private static byte[] readPixels(ByteBuffer buffer, int length) {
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
