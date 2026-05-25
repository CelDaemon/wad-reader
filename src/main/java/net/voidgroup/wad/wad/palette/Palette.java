package net.voidgroup.wad.wad.palette;

import java.io.EOFException;
import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.SequenceLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.ReadableByteChannel;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.NoSuchElementException;

public final class Palette {
    public static final int COLOR_COUNT = 256;
    private static final HexFormat HEX_FORMAT = HexFormat.of().withUpperCase();
    private static final int COLOR_SIZE = 3;
    private static final SequenceLayout PALETTE_LAYOUT = MemoryLayout.sequenceLayout(
            COLOR_COUNT,
            MemoryLayout.sequenceLayout(
                    COLOR_SIZE,
                    ValueLayout.JAVA_BYTE
            )
    );
    private static final int PALETTE_SIZE = (int) PALETTE_LAYOUT.byteSize();

    private final int[] colors;

    private Palette(int[] colors) {
        this.colors = colors;
    }

    public static Palette read(ReadableByteChannel channel) throws IOException {
        final var buffer = ByteBuffer.allocate(PALETTE_SIZE);
        if(channel.read(buffer) != PALETTE_SIZE)
            throw new EOFException();
        final var colors = IntBuffer.allocate(COLOR_COUNT);
        for (int i = 0; i < COLOR_COUNT; i++) {
            var color = 0;
            final var bytes = new byte[COLOR_SIZE];
            buffer.get((int) PALETTE_LAYOUT.byteOffset(MemoryLayout.PathElement.sequenceElement(i)), bytes);
            for(var i1 = 0; i1 < COLOR_SIZE; i1++) {
                color |= (bytes[2 - i1] & 0xFF) << Byte.SIZE * i1;
            }
            colors.put(color);
        }
        return new Palette(colors.array());
    }

    private static String toHex(int color) {
        return '#' + HEX_FORMAT.toHexDigits(color, 6);
    }

    @Override
    public String toString() {
        final var builder = new StringBuilder();
        builder.append("Palette[");
        builder.append(toHex(colors[0]));
        for (final var color : colors) {
            builder.append(", ");
            builder.append(toHex(color));
        }
        builder.append(']');
        return builder.toString();
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Palette palette && Arrays.equals(palette.colors, colors);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(colors);
    }

    public int get(int index) {
        if(index < 0 || index >= COLOR_COUNT)
            throw new NoSuchElementException();
        return colors[index];
    }
}
