package io.github.bjornvdlaan.testvalues.collections;

import io.github.bjornvdlaan.testvalues.CollectionTestValue;
import io.github.bjornvdlaan.testvalues.TestValue;
import io.github.bjornvdlaan.testvalues.primitives.TestPrimitives;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TestSet<E> implements CollectionTestValue<Set<E>, E> {
    private final TestValue<E> elementValue;
    private int size = TestPrimitives.integerBetween(1, 10).get();

    private TestSet(TestValue<E> elementValue) {
        this.elementValue = elementValue;
    }

    public static <E> TestSet<E> of(TestValue<E> elementTestValue) {
        return new TestSet<>(elementTestValue);
    }

    @Override
    public Set<E> get() {
        return IntStream
                .range(0, size).mapToObj(i -> this.elementValue.get())
                .collect(Collectors.toSet());
    }

    public TestSet<E> ofSize(int size) {
        if (size < 0) {
            throw new IllegalArgumentException();
        }

        this.size = size;
        return this;
    }
}
