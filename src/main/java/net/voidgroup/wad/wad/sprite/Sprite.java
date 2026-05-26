package net.voidgroup.wad.wad.sprite;

import net.voidgroup.wad.wad.palette.Palette;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SeekableByteChannel;
import java.util.Arrays;

public class Sprite {
    private static final int EMPTY = -1;

    private final int width;
    private final int height;
    private final int[] pixels;

    private Sprite(int width, int height, int[] pixels) {
        this.width = width;
        this.height = height;
        this.pixels = pixels;
    }

    public static Sprite read(SeekableByteChannel channel, Palette palette) throws IOException {
        final var buffer = ByteBuffer.allocateDirect(20480).order(ByteOrder.LITTLE_ENDIAN);
        channel.read(buffer);
        buffer.flip();
        final var header = PatchHeader.read(buffer);
        final var columnOffsets = header.getColumns();
        final var width = header.getWidth();
        final var height = header.getHeight();
        final var pixels = new int[width * height];
        for (int i = 0; i < width; i++) {
            final var column = new int[height];
            Arrays.fill(column, EMPTY);
            buffer.position(columnOffsets[i]);
            processColumn(column, Post.readChain(buffer), palette);
            writeColumn(column, pixels, i, width);
        }
        return new Sprite(width, height, pixels);
    }

    private static void writeColumn(int[] source, int[] dest, int index, int width) {
        for (int i = 0; i < source.length; i++) {
            dest[index + width * i] = source[i];
        }
    }

    private static void processColumn(int[] column, Post[] posts, Palette palette) {
        for (final var post : posts) {
            final var offset = post.getOffset();
            final var pixels = post.getPixels();
            for (int i = 0; i < pixels.length; i++) {
                column[Byte.toUnsignedInt(offset) + i] = palette.get(Byte.toUnsignedInt(pixels[i]));
            }
        }
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Sprite picture && Arrays.equals(picture.pixels, pixels);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(pixels);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int[] getPixels() {
        return pixels;
    }
}
