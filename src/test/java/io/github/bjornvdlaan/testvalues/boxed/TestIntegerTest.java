package io.github.bjornvdlaan.testvalues.boxed;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TestIntegerTest {
    @Test
    void testBasicGeneration() {
        Integer value = TestInteger.with().get();
        assertThat(value).isBetween(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    @Test
    void testBasicGenerationShortcut() {
        Integer value = TestInteger.getValue();
        assertThat(value).isBetween(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    @Test
    void testLowerBoundMustBeLowerThanUpperBound() {
        assertThatThrownBy(() -> TestInteger.with().between(10, -10).get())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testWithLowerBound() {
        Integer value = TestInteger.with().lowerBound(0).get();
        assertThat(value).isBetween(0, Integer.MAX_VALUE);
    }

    @Test
    void testWithUpperBound() {
        Integer value = TestInteger.with().upperBound(0).get();
        assertThat(value).isBetween(Integer.MIN_VALUE, 0);
    }

    @Test
    void testBetween() {
        Integer value = TestInteger.with().between(-10, 10).get();
        assertThat(value).isBetween(-10, 10);
    }

    @Test
    void testNegativeGeneration() {
        Integer value = TestInteger.with().between(-5, -1).get();
        assertThat(value).isBetween(-5, -1);
    }
}
