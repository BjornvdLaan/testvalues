package io.github.bjornvdlaan.testvalues.collections;

import io.github.bjornvdlaan.testvalues.CollectionTestValue;
import io.github.bjornvdlaan.testvalues.TestValue;
import io.github.bjornvdlaan.testvalues.primitives.TestPrimitives;

import java.util.List;
import java.util.stream.IntStream;

public class TestList<E> implements CollectionTestValue<List<E>, E> {
    private final TestValue<E> elementValue;
    private int size = TestPrimitives.integerBetween(1, 10).get();

    private TestList(TestValue<E> elementValue) {
        this.elementValue = elementValue;
    }

    public static <E> TestList<E> of(TestValue<E> elementTestValue) {
        return new TestList<>(elementTestValue);
    }

    @Override
    public List<E> get() {
        return IntStream
                .range(0, size).mapToObj(i -> this.elementValue.get())
                .toList();
    }

    public TestList<E> ofSize(int size) {
        if (size < 0) {
            throw new IllegalArgumentException();
        }

        this.size = size;
        return this;
    }
}
