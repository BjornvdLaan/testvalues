package io.github.bjornvdlaan.testvalues.primitives;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TestIntegerTest {
    @Test
    void testBasicGeneration() {
        Integer value = new TestInteger().get();
        assertThat(value).isBetween(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    @Test
    void testLowerBoundMustBeLowerThanUpperBound() {
        assertThatThrownBy(() -> new TestInteger().between(10, -10).get())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testBetween() {
        Integer value = new TestInteger().between(-10, 10).get();
        assertThat(value).isBetween(-10, 10);
    }

    @Test
    void testNegativeGeneration() {
        Integer value = new TestInteger().between(-5, -1).get();
        assertThat(value).isBetween(-5, -1);
    }
}
