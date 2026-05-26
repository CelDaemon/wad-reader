package net.voidgroup.wad;

import net.voidgroup.wad.wad.sprite.Sprite;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class PAMWriter implements AutoCloseable {
    public static final String EXTENSION = "pam";
    private static final char WHITESPACE = '\n';
    private static final byte BIT_DEPTH = 8;
    private static final byte COLOR_CHANNELS = 3;
    private static final byte CHANNELS = COLOR_CHANNELS + 1;
    private static final byte[] TRANSPARENT_PIXEL = new byte[] { 0x00, 0x00, 0x00, 0x00 };
    private final WritableByteChannel channel;
    private final ByteBuffer writeBuffer;
    private final ByteBuffer readBuffer;
    private PAMWriter(WritableByteChannel channel, ByteBuffer buffer) {
        this.channel = channel;
        this.writeBuffer = buffer;
        this.readBuffer = writeBuffer.slice(0, writeBuffer.capacity());
    }
    public static PAMWriter open(Path path, int width, int height) throws IOException {
        final var channel = (FileChannel) Files.newByteChannel(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        final var headerBuffer = writeHeader(channel, width, height);
        final var fileBuffer = ByteBuffer.allocateDirect(headerBuffer.remaining() + width * height * CHANNELS);
        fileBuffer.put(headerBuffer);
        return new PAMWriter(channel, fileBuffer);
    }
    private static ByteBuffer writeHeader(WritableByteChannel channel, int width, int height) throws IOException {
        final var builder = new StringBuilder();
        writeMarker(builder, "P7");
        writeField(builder, "WIDTH", width);
        writeField(builder, "HEIGHT", height);
        writeField(builder, "DEPTH", 3);
        writeField(builder, "MAXVAL", (1 << BIT_DEPTH) - 1);
        writeField(builder, "TUPLTYPE", "RGB_ALPHA");
        writeMarker(builder, "ENDHDR");
        return StandardCharsets.US_ASCII.encode(builder.toString());
    }

    private static void writeMarker(StringBuilder builder, String marker) {
        builder.append(marker);
        builder.append(WHITESPACE);
    }

    private static void writeField(StringBuilder builder, String name, String value) {
        builder.append(name);
        builder.append(" ");
        builder.append(value);
        builder.append(WHITESPACE);
    }
    private static void writeField(StringBuilder writer, String name, int value) {
        writeField(writer, name, String.valueOf(value));
    }

    public void writePixels(int[] pixels) {
        for (final var pixel : pixels) {
            if(pixel == Sprite.EMPTY) {
                writeBuffer.put(TRANSPARENT_PIXEL);
                continue;
            }
            for (int i = 0; i < COLOR_CHANNELS; i++) {
                writeBuffer.put((byte) (pixel >> Byte.SIZE * (COLOR_CHANNELS - 1 - i)));
            }
            writeBuffer.put((byte) 0xFF);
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
