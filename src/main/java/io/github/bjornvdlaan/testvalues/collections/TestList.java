package io.github.bjornvdlaan.testvalues.collections;

import io.github.bjornvdlaan.testvalues.TestValueConfiguration;
import io.github.bjornvdlaan.testvalues.boxed.IntValueGenerator;
import io.github.bjornvdlaan.testvalues.TestCollectionGenerator;
import io.github.bjornvdlaan.testvalues.TestValueGenerator;

import java.util.List;
import java.util.stream.IntStream;

public class ListValueGenerator<E> extends TestCollectionGenerator<List<E>, E> {
    private int size = IntValueGenerator.with().between(1, 10).get();

    private ListValueGenerator(TestValueGenerator<E> elementGenerator) {
        this.elementGenerator = elementGenerator;
    }

    public static <E> ListValueGenerator<E> of(TestValueGenerator<E> elementGenerator) {
        return new ListValueGenerator<>(elementGenerator);
    }

    @Override
    public List<E> get() {
        return IntStream
                .range(0, size).mapToObj(i -> this.elementGenerator.get())
                .toList();
    }

    public ListValueGenerator<E> ofSize(int size) {
        if (size < 0) {
            throw new IllegalArgumentException();
        }

        this.size = size;
        return this;
    }

    public ListValueGenerator<E> withConfiguration(TestValueConfiguration configuration) {
        this.setConfiguration(configuration);
        return this;
    }
}
