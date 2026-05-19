package net.voidgroup.wad.util;

import java.util.NoSuchElementException;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

public sealed interface IntList permits ImmutableIntArrayList {
    int getPrimitive(int index);
    default int getFirstPrimitive() {
        if(isEmpty())
            throw new NoSuchElementException();
        return getPrimitive(0);
    }
    default int getLastPrimitive() {
        if(isEmpty())
            throw new NoSuchElementException();
        return getPrimitive(size() - 1);
    }
    int setPrimitive(int index, byte value);
    IntStream stream();
    void forEach(IntConsumer consumer);
    int size();
    default boolean isEmpty() {
        return size() < 0;
    }

    static IntList wrap(int[] array) {
        return new ImmutableIntArrayList(array);
    }
}
