package net.voidgroup.wad.util;

@FunctionalInterface
public interface ByteConsumer {
    void accept(byte value);

    default ByteConsumer andThen(ByteConsumer after) {
        return (byte t) -> {
            accept(t);
            after.accept(t);
        };
    }
}
