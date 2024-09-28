package io.github.bjornvdlaan.testvalues.collection;

import io.github.bjornvdlaan.testvalues.TestValue;

public final class TestCollections {
    private TestCollections() {}

    public static <E> TestList<E> listOf(TestValue<E> elementTestValue) {
        return new TestList<>(elementTestValue);
    }

    public static <E> TestSet<E> setOf(TestValue<E> elementTestValue) {
        return new TestSet<>(elementTestValue);
    }
}
