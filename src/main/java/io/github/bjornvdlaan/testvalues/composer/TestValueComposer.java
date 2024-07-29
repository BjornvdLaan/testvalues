package io.github.bjornvdlaan.testvalues.composer;

import io.github.bjornvdlaan.testvalues.TestValue;

import java.util.function.BiFunction;

public final class TestValueComposer {
    private TestValueComposer() {
        throw new IllegalArgumentException();
    }

    public static <A extends TestValue<?>, B extends TestValue<?>, R> TestValue<R> compose(A a, B b, BiFunction<A, B, R> composeFunction) {
        return new ComposedTestValue<>(() -> composeFunction.apply(a, b));
    }
}
