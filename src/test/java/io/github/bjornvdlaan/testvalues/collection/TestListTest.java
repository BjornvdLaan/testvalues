package io.github.bjornvdlaan.testvalues.collection;

import io.github.bjornvdlaan.testvalues.value.TestValues;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class TestListTest {
    @Test
    void testBasicGeneration() {
        List<Integer> listValue = TestCollections.listOf(TestValues.integer())
                .ofSize(10)
                .get();

        assertThat(listValue).hasSize(10);
    }
}
