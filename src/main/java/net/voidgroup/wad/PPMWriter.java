package net.voidgroup.wad;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class PPMWriter implements AutoCloseable {
    private static final char WHITESPACE = '\n';
    private static final byte BIT_DEPTH = 8;
    private static final byte CHANNELS = 3;
    private final WritableByteChannel channel;
    private final ByteBuffer writeBuffer;
    private final ByteBuffer readBuffer;
    private PPMWriter(WritableByteChannel channel, ByteBuffer buffer) {
        this.channel = channel;
        this.writeBuffer = buffer;
        this.readBuffer = writeBuffer.slice(0, writeBuffer.capacity());
    }
    public static PPMWriter open(Path path, int width, int height) throws IOException {
        final var channel = (FileChannel) Files.newByteChannel(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        final var headerBuffer = writeHeader(channel, width, height);
        final var fileBuffer = ByteBuffer.allocateDirect(headerBuffer.remaining() + width * height * CHANNELS);
        fileBuffer.put(headerBuffer);
        return new PPMWriter(channel, fileBuffer);
    }
    private static ByteBuffer writeHeader(WritableByteChannel channel, int width, int height) throws IOException {
        final var builder = new StringBuilder();
        writeField(builder, "P6");
        writeField(builder, width);
        writeField(builder, height);
        writeField(builder, (1 << BIT_DEPTH) - 1);
        return StandardCharsets.US_ASCII.encode(builder.toString());
    }

    private static void writeField(StringBuilder builder, String value) throws IOException {
        builder.append(value);
        builder.append(WHITESPACE);
    }
    private static void writeField(StringBuilder writer, int value) throws IOException {
        writeField(writer, String.valueOf(value));
    }

    public void writePixels(int[] pixels) throws IOException {
        for (final var pixel : pixels) {
            for (int i = 0; i < 3; i++) {
                writeBuffer.put((byte) (pixel >> Byte.SIZE * (2 - i)));
            }
        }
    }

    public void flush() throws IOException {
        final var pos = readBuffer.position();
        final var buffer = readBuffer.slice(pos, writeBuffer.position() - pos);
        channel.write(buffer);
    }

    @Override
    public void close() throws Exception {
        flush();
        channel.close();
        if(writeBuffer.position() != writeBuffer.capacity())
            throw new IllegalStateException("Closed with incomplete output");
    }
}
