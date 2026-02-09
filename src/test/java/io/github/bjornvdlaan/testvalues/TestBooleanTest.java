package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TestBooleanTest {

    @Test
    void anyBoolean_shouldReturnBoolean() {
        boolean result = TestBoolean.anyBoolean();

        assertThat(result).isIn(true, false);
    }

    @Test
    void anyBoolean_withHighProbability_shouldMostlyReturnTrue() {
        int trueCount = 0;
        for (int i = 0; i < 1000; i++) {
            if (TestBoolean.anyBoolean(0.95)) {
                trueCount++;
            }
        }

        assertThat(trueCount).isGreaterThan(900);
    }

    @Test
    void anyBoolean_withZeroProbability_shouldAlwaysReturnFalse() {
        for (int i = 0; i < 100; i++) {
            assertThat(TestBoolean.anyBoolean(0.0)).isFalse();
        }
    }

    @Test
    void anyBoolean_withOneProbability_shouldAlwaysReturnTrue() {
        for (int i = 0; i < 100; i++) {
            assertThat(TestBoolean.anyBoolean(1.0)).isTrue();
        }
    }
}
