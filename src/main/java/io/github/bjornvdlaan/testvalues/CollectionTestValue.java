package io.github.bjornvdlaan.testvalues;

import java.util.Collection;

public interface CollectionTestValue<T extends Collection<E>, E> extends TestValue<T> {
    T get();
}
