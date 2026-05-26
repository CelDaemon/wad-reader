package net.voidgroup.wad.wad;

import java.io.IOException;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ByteChannel;
import java.util.Arrays;

public record Header(Type type, int lumpCount, int directoryOffset) {
    private static final byte[] MAGIC  = { 'W', 'A', 'D' };
    private static final StructLayout HEADER_LAYOUT =
            MemoryLayout.structLayout(
                    ValueLayout.JAVA_BYTE.withName("type"),
                    MemoryLayout.sequenceLayout(MAGIC.length, ValueLayout.JAVA_BYTE).withName("magic"),
                    ValueLayout.JAVA_INT.withName("lumpCount"),
                    ValueLayout.JAVA_INT.withName("directoryOffset")
            );
    private static final int HEADER_SIZE = (int) HEADER_LAYOUT.byteSize();
    public static Header read(ByteChannel channel) throws IOException {
        final var buffer = ByteBuffer.allocate(HEADER_SIZE).order(ByteOrder.LITTLE_ENDIAN);
        channel.read(buffer);
        buffer.flip();
        final var type = Type.read(buffer.get());
        final var magic = new byte[MAGIC.length];
        buffer.get(magic);
        if(!Arrays.equals(magic, MAGIC))
            throw new WADException("Magic did not match, not a WAD file?");
        final var lumpCount = buffer.getInt();
        final var directoryOffset = buffer.getInt();
        return new Header(type, lumpCount, directoryOffset);
    }

    public enum Type {
        INTERNAL,
        PATCH;
        private static Type read(byte value) {
            return switch (value) {
                case 'I' -> Type.INTERNAL;
                case 'P' -> Type.PATCH;
                default -> throw new WADException("Invalid WAD type: " + value);
            };
        }
    }
}
