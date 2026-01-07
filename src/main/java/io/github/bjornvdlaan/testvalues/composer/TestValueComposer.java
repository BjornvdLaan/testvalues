package io.github.bjornvdlaan.testvalues.composer;

import io.github.bjornvdlaan.testvalues.TestValue;

import java.util.function.BiFunction;

public final class TestValueComposer {
    private TestValueComposer() {
        throw new IllegalArgumentException("This constructor is private. Use the static factory methods instead.");
    }

    // TODO: Does not work properly yet because of invariance. SingleTestValue<A> is not a subclass of TestValue<A>.
    public static <A, B, R> TestValue<R> compose(TestValue<A> a, TestValue<B> b, BiFunction<A, B, R> composeFunction) {
        return new ComposedTestValue<>(() -> composeFunction.apply(a.get(), b.get()));
    }
}
