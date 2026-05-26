package net.voidgroup.wad.wad.sprite;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public final class Post {

    private static final byte OFFSET_TERMINATOR = (byte) 0xFF;
    private static final Post TERMINATOR = new Post(OFFSET_TERMINATOR, new byte[0]);

    private final int offset;
    private final byte[] pixels;

    private Post(int offset, byte[] pixels) {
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
        return new Post(Byte.toUnsignedInt(offset), pixels);
    }

    public static List<Post> readChain(ByteBuffer buffer) {
        final var posts = new ArrayList<Post>();

        while (true) {
            final var post = read(buffer);
            if(post.offset == OFFSET_TERMINATOR)
                break;
            posts.add(post);
        }

        return posts;
    }

    private static byte[] readPixels(ByteBuffer buffer, int length) {
        final var pixels = new byte[length];
        buffer.get(pixels);
        return pixels;
    }

    public int getOffset() {
        return offset;
    }

    public byte[] getPixels() {
        return pixels;
    }
}
