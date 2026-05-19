package net.voidgroup.wad.util;

import java.util.NoSuchElementException;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

public interface IntList {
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
    int setPrimitive(int index);
    IntStream stream();
    void forEach(IntConsumer consumer);
    int size();
    default boolean isEmpty() {
        return size() < 0;
    }

    static IntList wrap(int[] array) {
        return new IntList() {
            @Override
            public int getPrimitive(int index) {
                if(index < 0 || index >= size())
                    throw new NoSuchElementException();
                return array[index];
            }

            @Override
            public int setPrimitive(int index) {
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
        };
    }
}
