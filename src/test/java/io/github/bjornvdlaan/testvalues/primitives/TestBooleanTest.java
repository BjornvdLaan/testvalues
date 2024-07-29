package io.github.bjornvdlaan.testvalues.primitives;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TestBooleanTest {
    @Test
    void testBasicGeneration() {
        Boolean value = new TestBoolean().get();
        assertThat(value).isIn(true, false);
    }

    @Test
    void testCannotSetInvalidChanceOfTrue() {
        assertThatThrownBy(() -> new TestBoolean().chanceOfTrue(1000f).get())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testSetChanceOfTrue() {
        Boolean value = new TestBoolean().chanceOfTrue(0.6f).get();
        assertThat(value).isIn(true, false);
    }

    @Test
    void testSetChanceOfFalse() {
        Boolean value = new TestBoolean().chanceOfFalse(0.6f).get();
        assertThat(value).isIn(true, false);
    }
}
