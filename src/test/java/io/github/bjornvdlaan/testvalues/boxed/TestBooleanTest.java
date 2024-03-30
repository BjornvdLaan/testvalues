package io.github.bjornvdlaan.testvalues.boxed;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TestBooleanTest {
    @Test
    void testBasicGeneration() {
        Boolean value = TestBoolean.with().get();
        assertThat(value).isIn(true, false);
    }

    @Test
    void testBasicGenerationShortcut() {
        Boolean value = TestBoolean.getValue();
        assertThat(value).isIn(true, false);
    }

    @Test
    void testCannotSetInvalidChanceOfTrue() {
        assertThatThrownBy(() -> TestBoolean.with().chanceOfTrue(1000f).get())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testSetChanceOfTrue() {
        Boolean value = TestBoolean.with().chanceOfTrue(0.6f).get();
        assertThat(value).isIn(true, false);
    }

    @Test
    void testSetChanceOfFalse() {
        Boolean value = TestBoolean.with().chanceOfFalse(0.6f).get();
        assertThat(value).isIn(true, false);
    }
}
