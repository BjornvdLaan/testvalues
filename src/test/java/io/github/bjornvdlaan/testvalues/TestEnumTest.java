package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TestEnumTest {

    private enum Color { RED, GREEN, BLUE }

    @Test
    void anyEnum_shouldReturnValueFromEnum() {
        Color result = TestEnum.anyEnum(Color.class);

        assertThat(result).isIn(Color.RED, Color.GREEN, Color.BLUE);
    }

    @Test
    void anyEnum_shouldDistributeAcrossValues() {
        Set<Color> seen = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            seen.add(TestEnum.anyEnum(Color.class));
        }

        assertThat(seen).containsExactlyInAnyOrder(Color.RED, Color.GREEN, Color.BLUE);
    }
}
