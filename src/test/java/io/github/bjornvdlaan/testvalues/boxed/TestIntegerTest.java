package io.github.bjornvdlaan.testvalues.boxed;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class IntValueGeneratorTest {
    @Test
    void testBasicGeneration() {
        Integer value = IntValueGenerator.withDefault().get();
        assertThat(value).isBetween(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    @Test
    void testLowerBoundMustBeLowerThanUpperBound() {
        assertThatThrownBy(() -> IntValueGenerator.with().between(10, -10).get())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testWithLowerBound() {
        Integer value = IntValueGenerator.with().lowerBound(0).get();
        assertThat(value).isBetween(0, Integer.MAX_VALUE);
    }

    @Test
    void testWithUpperBound() {
        Integer value = IntValueGenerator.with().upperBound(0).get();
        assertThat(value).isBetween(Integer.MIN_VALUE, 0);
    }

    @Test
    void testBetween() {
        Integer value = IntValueGenerator.with().between(-10, 10).get();
        assertThat(value).isBetween(-10, 10);
    }

    @Test
    void testNegativeGeneration() {
        Integer value = IntValueGenerator.with().between(-5, -1).get();
        assertThat(value).isBetween(-5, -1);
    }
}
