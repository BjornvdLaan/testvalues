package io.github.bjornvdlaan.testvalues.functional;

import io.github.bjornvdlaan.testvalues.SingleTestValue;

import java.util.function.Supplier;

public class FunctionBasedTestValue<T> extends SingleTestValue<T> {
    private final Supplier<T> elementSupplier;

    private FunctionBasedTestValue(Supplier<T> elementSupplier) {
        this.elementSupplier = elementSupplier;
    }

    public static <T> FunctionBasedTestValue<T> with(Supplier<T> elementSupplier) {
        return new FunctionBasedTestValue<>(elementSupplier);
    }

    @Override
    public T get() {
        return elementSupplier.get();
    }
}
