package net.voidgroup.wad.wad;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;

public class LumpChannel implements ReadableByteChannel {
    private final Lump lump;
    private final SeekableByteChannel channel;
    private long position;

    public LumpChannel(Lump lump, SeekableByteChannel channel) {
        this.lump = lump;
        this.channel = channel;
    }

    public void ensurePosition() throws IOException {
        final var targetPosition = lump.dataOffset() + position;
        if(channel.position() != targetPosition)
            channel.position(targetPosition);
    }

    @Override
    public int read(ByteBuffer dst) throws IOException {
        ensurePosition();
        final var read = channel.read(dst);
        position += read;
        return read;
    }

    @Override
    public boolean isOpen() {
        return channel.isOpen();
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }
}
