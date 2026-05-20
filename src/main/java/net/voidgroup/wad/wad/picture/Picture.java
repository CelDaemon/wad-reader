package net.voidgroup.wad.wad.picture;

import java.io.IOException;
import java.nio.channels.SeekableByteChannel;
import java.util.Arrays;

public class Picture {
    private final byte[] pixels;

    private Picture(byte[] pixels) {
        this.pixels = pixels;
    }

    public static Picture read(SeekableByteChannel channel) throws IOException {
        final var header = PatchHeader.read(channel);
        return new Picture(new byte[0]);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Picture picture && Arrays.equals(picture.pixels, pixels);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(pixels);
    }
}
