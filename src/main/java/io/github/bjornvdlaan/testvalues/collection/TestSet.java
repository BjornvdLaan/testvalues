package io.github.bjornvdlaan.testvalues.collection;

import io.github.bjornvdlaan.testvalues.CollectionTestValue;
import io.github.bjornvdlaan.testvalues.TestValue;

import java.util.HashSet;
import java.util.Set;

public final class TestSet<E> implements CollectionTestValue<Set<E>, E> {
    private final TestList<E> list;

    TestSet(TestValue<E> elementValue) {
        this.list = TestCollections.listOf(elementValue);
    }

    @Override
    public Set<E> get() {
        return new HashSet<>(list.get());
    }

    public TestSet<E> ofSize(int size) {
        list.ofSize(size);
        return this;
    }
}
