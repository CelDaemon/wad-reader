package net.voidgroup.wad;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class PPMWriter implements AutoCloseable {
    private static final char WHITESPACE = '\n';
    private static final byte BIT_DEPTH = 8;
    private final OutputStream stream;
    private final int size;
    private int cursor;
    private PPMWriter(OutputStream stream, int size) {
        this.stream = stream;
        this.size = size;
    }
    public static PPMWriter open(Path path, int width, int height) throws IOException {
        final var stream = Files.newOutputStream(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        final var writer = new BufferedWriter(new OutputStreamWriter(stream));
        writeField(writer, "P6");
        writeField(writer, width);
        writeField(writer, height);
        writeField(writer, (1 << BIT_DEPTH) - 1);
        writer.flush();
        return new PPMWriter(stream, width * height);
    }

    private static void writeField(Writer writer, String value) throws IOException {
        writer.append(value);
        writer.append(WHITESPACE);
    }
    private static void writeField(Writer writer, int value) throws IOException {
        writeField(writer, String.valueOf(value));
    }

    public void writePixels(int[] pixels) throws IOException {
        if(cursor + pixels.length > size)
            throw new RuntimeException("Out of bounds write");

        for (final var pixel : pixels) {
            final var bytes = new byte[3];

            for (int i = 0; i < 3; i++) {
                bytes[i] = (byte) (pixel >> Byte.SIZE * (2 - i));
            }

            stream.write(bytes);
        }

        cursor += pixels.length;
    }

    @Override
    public void close() throws Exception {
        stream.close();
        if(cursor != size)
            throw new IllegalStateException("Closed with incomplete output");
    }
}
