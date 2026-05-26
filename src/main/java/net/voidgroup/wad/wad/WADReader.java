package net.voidgroup.wad.wad;

import net.voidgroup.wad.wad.lump.Lump;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;

public final class WADReader {
    public static WAD read(FileChannel channel) {
        try {
            final var buffer = channel.map(FileChannel.MapMode.READ_ONLY, 0, channel.size());
            final var header = Header.read(channel);
            final var lumps = Lump.readDirectory(channel, header);
            return new WAD(header.type(), lumps, channel, buffer);
        } catch (IOException e) {
            throw new RuntimeException("Failed to open wad file");
        }
    }

    public static WAD read(Path path) {
        final var channel = open(path);
        try {
            return read(channel);
        } catch (Exception e) {
            try {
                channel.close();
            } catch (Exception ce) {
                ce.printStackTrace();
            }
            throw e;
        }
    }

    private static FileChannel open(Path path) {
        try {
            return (FileChannel) Files.newByteChannel(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to open file");
        }
    }
}
