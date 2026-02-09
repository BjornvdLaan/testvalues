package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestNumberTest {

    @Test
    void anyInt_shouldReturnInteger() {
        int result = TestNumber.anyInt();

        assertThat(result).isNotNull();
    }

    @Test
    void anyInt_withBound_shouldBeInRange() {
        for (int i = 0; i < 100; i++) {
            int result = TestNumber.anyInt(10);

            assertThat(result).isBetween(0, 9);
        }
    }

    @Test
    void anyInt_withMinMax_shouldBeInRange() {
        for (int i = 0; i < 100; i++) {
            int result = TestNumber.anyInt(5, 15);

            assertThat(result).isBetween(5, 14);
        }
    }

    @Test
    void anyInt_withMinMax_shouldThrowWhenMinEqualsMax() {
        assertThatThrownBy(() -> TestNumber.anyInt(5, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("min must be less than max");
    }

    @Test
    void anyPositiveInt_shouldBePositive() {
        for (int i = 0; i < 100; i++) {
            int result = TestNumber.anyPositiveInt();

            assertThat(result).isPositive();
        }
    }

    @Test
    void anyLong_shouldReturnLong() {
        long result = TestNumber.anyLong();

        assertThat(result).isNotNull();
    }

    @Test
    void anyDouble_shouldReturnBetweenZeroAndOne() {
        for (int i = 0; i < 100; i++) {
            double result = TestNumber.anyDouble();

            assertThat(result).isBetween(0.0, 1.0);
        }
    }

    @Test
    void anyDouble_withRange_shouldBeInRange() {
        for (int i = 0; i < 100; i++) {
            double result = TestNumber.anyDouble(10.0, 20.0);

            assertThat(result).isBetween(10.0, 20.0);
        }
    }

    @Test
    void anyFloat_shouldReturnBetweenZeroAndOne() {
        for (int i = 0; i < 100; i++) {
            float result = TestNumber.anyFloat();

            assertThat(result).isBetween(0.0f, 1.0f);
        }
    }

    @Test
    void anyFloat_withRange_shouldBeInRange() {
        for (int i = 0; i < 100; i++) {
            float result = TestNumber.anyFloat(5.0f, 15.0f);

            assertThat(result).isBetween(5.0f, 15.0f);
        }
    }
}
