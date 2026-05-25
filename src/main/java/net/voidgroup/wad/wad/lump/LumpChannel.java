package net.voidgroup.wad.wad.lump;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;

public final class LumpChannel implements SeekableByteChannel {
    private final int offset;
    private final int size;
    private final SeekableByteChannel channel;
    private long position;

    public LumpChannel(int offset, int size, SeekableByteChannel channel) {
        this.offset = offset;
        this.size = size;
        this.channel = channel;
    }

    public void alignChannel() throws IOException {
        final var targetPosition = offset + position;
        if(channel.position() != targetPosition)
            channel.position(targetPosition);
    }

    @Override
    public int read(ByteBuffer dst) throws IOException {
        final var remaining = (int) (size() - position);
        final var truncated = remaining < dst.remaining();
        final var intermediate = truncated ? ByteBuffer.allocate(remaining) : dst;
        alignChannel();
        final var read = channel.read(intermediate);
        if(truncated) {
            intermediate.flip();
            dst.put(intermediate);
        }
        position += read;
        return read;
    }

    @Override
    public boolean isOpen() {
        return channel.isOpen();
    }

    @Override
    public long position() {
        return position;
    }

    @Override
    public SeekableByteChannel position(long newPosition) {
        if(newPosition > size())
            throw new IndexOutOfBoundsException();
        position = newPosition;
        return this;
    }

    @Override
    public long size() {
        return size;
    }

    @Override
    public int write(ByteBuffer src) {
        throw new UnsupportedOperationException();
    }

    @Override
    public SeekableByteChannel truncate(long size) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }
}
