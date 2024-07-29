package io.github.bjornvdlaan.testvalues.collections;

import io.github.bjornvdlaan.testvalues.primitives.TestPrimitives;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class TestListTest {
    @Test
    void testBasicGeneration() {
        List<Integer> listValue = TestList
                .of(TestPrimitives.integer())
                .ofSize(10)
                .get();

        assertThat(listValue).hasSize(10);
    }
}
