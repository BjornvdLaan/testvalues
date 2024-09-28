package io.github.bjornvdlaan.testvalues.collection;

import io.github.bjornvdlaan.testvalues.CollectionTestValue;
import io.github.bjornvdlaan.testvalues.TestValue;
import io.github.bjornvdlaan.testvalues.value.TestValues;

import java.util.List;
import java.util.stream.IntStream;

public class TestList<E> implements CollectionTestValue<List<E>, E> {
    private final TestValue<E> elementValue;
    private int size = TestValues.integerBetween(1, 10).get();

    TestList(TestValue<E> elementValue) {
        this.elementValue = elementValue;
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
