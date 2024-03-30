package io.github.bjornvdlaan.testvalues;

import java.util.Collection;

public abstract class CollectionTestValue<T extends Collection<E>, E> implements TestValue<T> {
    protected TestValue<E> elementTestValue;

    public abstract T get();

    public CollectionTestValue<T, E> withConfiguration(TestValueConfiguration configuration) {
        this.elementTestValue.withConfiguration(configuration);
        return this;
    }
}
