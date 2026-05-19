package net.voidgroup.wad.wad.palette;

import net.voidgroup.wad.util.IntList;

import java.io.IOException;
import java.io.StringWriter;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.SequenceLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.util.*;

public record Palette(IntList colors) {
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
        return new Palette(IntList.wrap(colors));
    }

    private static String toHex(int color) {
        return '#' + HEX_FORMAT.toHexDigits(color, 6);
    }

    @Override
    public String toString() {
        final var builder = new StringBuilder();
        builder.append("Palette[");
        builder.append(toHex(colors.getFirstPrimitive()));
        colors.forEach(color -> {
            builder.append(", ");
            builder.append(toHex(color));
        });
        builder.append(']');
        return builder.toString();
    }

    public int get(int index) {
        return colors.getPrimitive(index);
    }
}
