package net.voidgroup.wad.wad;

import net.voidgroup.wad.wad.lump.Lump;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class WADReader {
    public static WAD read(FileChannel channel) {
        try {
            final var header = Header.read(channel);
            final var lumps = readDirectory(channel, header);
            return new WAD(header.type(), lumps, channel);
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

    private static List<Lump> readDirectory(SeekableByteChannel channel, Header header) throws IOException {
        final var oldPosition = channel.position();
        channel.position(header.directoryOffset());

        final var list = new ArrayList<Lump>();

        for (var i = 0; i < header.lumpCount(); i++) {
            list.add(Lump.read(channel));
        }

        channel.position(oldPosition);

        return List.copyOf(list);
    }
}
