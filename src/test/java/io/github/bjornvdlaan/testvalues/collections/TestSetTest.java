package io.github.bjornvdlaan.testvalues.collections;

import io.github.bjornvdlaan.testvalues.primitives.TestPrimitives;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class TestSetTest {
    @Test
    void testBasicGeneration() {
        Set<Integer> setValue = TestSet
                .of(TestPrimitives.integer())
                .ofSize(10)
                .get();

        assertThat(setValue).hasSize(10);
    }
}
