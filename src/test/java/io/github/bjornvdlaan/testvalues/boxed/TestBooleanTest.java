package io.github.bjornvdlaan.testvalues.boxed;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class BooleanValueGeneratorTest {
    @Test
    void testBasicGeneration() {
        Boolean value = BooleanValueGenerator.withDefault().get();
        assertThat(value).isIn(true, false);
    }

    @Test
    void testCannotSetInvalidChanceOfTrue() {
        assertThatThrownBy(() -> BooleanValueGenerator.with().chanceOfTrue(1000f).get())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testSetChanceOfTrue() {
        Boolean value = BooleanValueGenerator.with().chanceOfTrue(0.6f).get();
        assertThat(value).isIn(true, false);
    }

    @Test
    void testSetChanceOfFalse() {
        Boolean value = BooleanValueGenerator.with().chanceOfFalse(0.6f).get();
        assertThat(value).isIn(true, false);
    }
}
