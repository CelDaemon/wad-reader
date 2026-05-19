package net.voidgroup.wad.wad.picture;

import java.io.IOException;
import java.nio.channels.SeekableByteChannel;
import java.util.List;

public record Picture(List<Byte> pixels) {
    public static Picture read(SeekableByteChannel channel) throws IOException {
        final var header = PatchHeader.read(channel);
        return new Picture(List.of());
    }
}
