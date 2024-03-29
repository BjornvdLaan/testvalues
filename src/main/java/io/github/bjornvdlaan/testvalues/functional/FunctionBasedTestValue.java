package io.github.bjornvdlaan.testvalues.functional;

import io.github.bjornvdlaan.testvalues.TestSingleValueGenerator;

import java.util.function.Supplier;

public class FunctionBasedTestValueGenerator<T> extends TestSingleValueGenerator<T> {
    private final Supplier<T> elementSupplier;

    private FunctionBasedTestValueGenerator(Supplier<T> elementSupplier) {
        this.elementSupplier = elementSupplier;
    }

    public static <T> FunctionBasedTestValueGenerator<T> with(Supplier<T> elementSupplier) {
        return new FunctionBasedTestValueGenerator<>(elementSupplier);
    }

    @Override
    public T get() {
        return elementSupplier.get();
    }
}
