package net.voidgroup.wad.util;

import java.util.NoSuchElementException;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

public final class ImmutableIntArrayList implements IntList {

    private final int[] array;

    ImmutableIntArrayList(int[] array) {
        this.array = array;
    }

    @Override
    public int getPrimitive(int index) {
        if(index < 0 || index >= size())
            throw new NoSuchElementException();
        return array[index];
    }

    @Override
    public int setPrimitive(int index, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream stream() {
        return IntStream.of(array);
    }

    @Override
    public void forEach(IntConsumer consumer) {
        stream().forEach(consumer);
    }

    @Override
    public int size() {
        return array.length;
    }
}
