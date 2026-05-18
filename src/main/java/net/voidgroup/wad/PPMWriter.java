package net.voidgroup.wad;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class PPMWriter implements AutoCloseable {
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
        writer.append("P6");
        writer.append('\n');
        writer.append(String.valueOf(width));
        writer.append('\n');
        writer.append(String.valueOf(height));
        writer.append('\n');
        writer.append(String.valueOf(255));
        writer.append('\n');
        writer.flush();
        return new PPMWriter(stream, width * height);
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
        if(cursor != size)
            IO.println("Did not write all pixels");
        stream.close();
    }
}
