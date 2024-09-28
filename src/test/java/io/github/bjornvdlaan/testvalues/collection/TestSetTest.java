package io.github.bjornvdlaan.testvalues.collection;

import io.github.bjornvdlaan.testvalues.value.TestValues;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class TestSetTest {
    @Test
    void testBasicGeneration() {
        Set<Integer> setValue = TestCollections.setOf(TestValues.integer())
                .ofSize(10)
                .get();

        assertThat(setValue).hasSize(10);
    }
}
