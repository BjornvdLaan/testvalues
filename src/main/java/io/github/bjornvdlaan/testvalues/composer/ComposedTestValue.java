package io.github.bjornvdlaan.testvalues.composer;

import io.github.bjornvdlaan.testvalues.TestValue;

import java.util.function.Supplier;

final class ComposedTestValue<T> implements TestValue<T> {
    private final Supplier<T> elementSupplier;

    ComposedTestValue(Supplier<T> elementSupplier) {
        this.elementSupplier = elementSupplier;
    }

    @Override
    public T get() {
        return elementSupplier.get();
    }
}
