package io.github.bjornvdlaan.testvalues.collections;

import io.github.bjornvdlaan.testvalues.CollectionTestValue;
import io.github.bjornvdlaan.testvalues.TestValue;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;
import io.github.bjornvdlaan.testvalues.boxed.TestInteger;

import java.util.List;
import java.util.stream.IntStream;

public class TestList<E> extends CollectionTestValue<List<E>, E> {
    private int size = TestInteger.with().between(1, 10).get();

    private TestList(TestValue<E> elementTestValue) {
        this.elementTestValue = elementTestValue;
    }

    public static <E> TestList<E> of(TestValue<E> elementTestValue) {
        return new TestList<>(elementTestValue);
    }

    @Override
    public List<E> get() {
        return IntStream
                .range(0, size).mapToObj(i -> this.elementTestValue.get())
                .toList();
    }

    public TestList<E> ofSize(int size) {
        if (size < 0) {
            throw new IllegalArgumentException();
        }

        this.size = size;
        return this;
    }

    public TestList<E> withConfiguration(TestValueConfiguration configuration) {
        this.elementTestValue.withConfiguration(configuration);
        return this;
    }
}
