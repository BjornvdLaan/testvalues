package nl.bjornvanderlaan.testvalues.composer;

import nl.bjornvanderlaan.testvalues.TestValueGenerator;
import nl.bjornvanderlaan.testvalues.functional.FunctionBasedTestValueGenerator;
import nl.bjornvanderlaan.testvalues.functional.TriFunction;

import java.util.function.BiFunction;

public class TestValueComposer {
    static <A extends TestValueGenerator, B extends TestValueGenerator, R> FunctionBasedTestValueGenerator<R> compose(A a, B b, BiFunction<A, B, R> composeFunction) {
        return FunctionBasedTestValueGenerator.with(() -> composeFunction.apply(a, b));
    }

    static <A extends TestValueGenerator, B extends TestValueGenerator, C extends TestValueGenerator, R> FunctionBasedTestValueGenerator<R> compose(A a, B b, C c, TriFunction<A, B, C, R> composeFunction) {
        return FunctionBasedTestValueGenerator.with(() -> composeFunction.apply(a, b, c));
    }
}
