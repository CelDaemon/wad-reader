package net.voidgroup.wad.wad;

import java.io.IOException;
import java.io.StringWriter;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.SequenceLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.util.*;

public record Palette(List<Integer> colors) implements Iterable<Integer> {
    private static final HexFormat HEX_FORMAT = HexFormat.of().withUpperCase();
    public static final int COLOR_COUNT = 256;
    private static final int COLOR_SIZE = 3;
    private static final SequenceLayout PALETTE_LAYOUT = MemoryLayout.sequenceLayout(
            COLOR_COUNT,
            MemoryLayout.sequenceLayout(
                    COLOR_SIZE,
                    ValueLayout.JAVA_BYTE
            )
    );
    private static final int PALETTE_SIZE = (int) PALETTE_LAYOUT.byteSize();

    public static Palette read(ReadableByteChannel channel) throws IOException {
        final var buffer = ByteBuffer.allocate(PALETTE_SIZE);
        channel.read(buffer);
        final var colors = new int[COLOR_COUNT];
        for (int i = 0; i < COLOR_COUNT; i++) {
            var color = 0;
            final var bytes = new byte[COLOR_SIZE];
            buffer.get((int) PALETTE_LAYOUT.byteOffset(MemoryLayout.PathElement.sequenceElement(i)), bytes);
            for(var i1 = 0; i1 < COLOR_SIZE; i1++) {
                color |= (bytes[2 - i1] & 0xFF) << Byte.SIZE * i1;
            }
            colors[i] = color;
        }
        return new Palette(Arrays.stream(colors).boxed().toList());
    }

    @Override
    public String toString() {
        try(final var writer = new StringWriter()) {
            writer.append("Palette[");
            writer.append(toHex(colors.getFirst()));
            for (final var color : colors) {
                writer.append(", ");
                writer.append('#');
                writer.append(HEX_FORMAT.toHexDigits(color, 6));
            }
            writer.append(']');
            return writer.toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String toHex(int color) {
        return '#' + HEX_FORMAT.toHexDigits(color, 6);
    }

    @Override
    public Iterator<Integer> iterator() {
        return colors.iterator();
    }

    public int get(int index) {
        return colors.get(index);
    }
}
