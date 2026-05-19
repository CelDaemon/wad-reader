package net.voidgroup.wad;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class PPMWriter implements AutoCloseable {
    private static final char WHITESPACE = '\n';
    private static final byte BIT_DEPTH = 8;
    private final WritableByteChannel channel;
    private final int size;
    private int cursor;
    private PPMWriter(WritableByteChannel channel, int size) {
        this.channel = channel;
        this.size = size;
    }
    public static PPMWriter open(Path path, int width, int height) throws IOException {
        final var channel = Files.newByteChannel(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        writeHeader(channel, width, height);
        return new PPMWriter(channel, width * height);
    }
    private static void writeHeader(WritableByteChannel channel, int width, int height) throws IOException {
        final var builder = new StringBuilder();
        writeField(builder, "P6");
        writeField(builder, width);
        writeField(builder, height);
        writeField(builder, (1 << BIT_DEPTH) - 1);
        final var buffer = StandardCharsets.US_ASCII.encode(builder.toString());
        channel.write(buffer);
    }

    private static void writeField(StringBuilder builder, String value) throws IOException {
        builder.append(value);
        builder.append(WHITESPACE);
    }
    private static void writeField(StringBuilder writer, int value) throws IOException {
        writeField(writer, String.valueOf(value));
    }

    public void writePixels(int[] pixels) throws IOException {
        if(cursor + pixels.length > size)
            throw new RuntimeException("Out of bounds write");

        final var buffer = ByteBuffer.allocate(pixels.length * 3);

        for (final var pixel : pixels) {
            for (int i = 0; i < 3; i++) {
                buffer.put((byte) (pixel >> Byte.SIZE * (2 - i)));
            }
        }

        buffer.rewind();
        channel.write(buffer);

        cursor += pixels.length;
    }

    @Override
    public void close() throws Exception {
        channel.close();
        if(cursor != size)
            throw new IllegalStateException("Closed with incomplete output");
    }
}
