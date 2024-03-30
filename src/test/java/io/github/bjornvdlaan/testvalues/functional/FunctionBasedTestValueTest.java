package io.github.bjornvdlaan.testvalues.functional;

import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class FunctionBasedTestValueTest {
    @Test
    void testBasicGeneration() {
        Iterator<Integer> iterator = List.of(1, 2, 3).iterator();

        FunctionBasedTestValue<Integer> testValue = FunctionBasedTestValue.with(iterator::next);

        assertThat(testValue.get()).isEqualTo(1);
        assertThat(testValue.get()).isEqualTo(2);
        assertThat(testValue.get()).isEqualTo(3);
    }
}
