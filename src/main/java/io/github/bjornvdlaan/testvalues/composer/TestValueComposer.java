package io.github.bjornvdlaan.testvalues.composer;

import io.github.bjornvdlaan.testvalues.TestValue;
import io.github.bjornvdlaan.testvalues.functional.FunctionBasedTestValue;

import java.util.function.BiFunction;

public class TestValueComposer {
    static <A extends TestValue, B extends TestValue, R> FunctionBasedTestValue<R> compose(A a, B b, BiFunction<A, B, R> composeFunction) {
        return FunctionBasedTestValue.with(() -> composeFunction.apply(a, b));
    }

    static <A extends TestValue, B extends TestValue, C extends TestValue, R> FunctionBasedTestValue<R> compose(A a, B b, C c, TriFunction<A, B, C, R> composeFunction) {
        return FunctionBasedTestValue.with(() -> composeFunction.apply(a, b, c));
    }

    @FunctionalInterface
    interface TriFunction<T, U, V, R> {
        R apply(T t, U u, V v);
    }
}
