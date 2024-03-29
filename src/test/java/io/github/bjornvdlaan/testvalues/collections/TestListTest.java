package io.github.bjornvdlaan.testvalues.collections;

import io.github.bjornvdlaan.testvalues.TestValueConfiguration;
import io.github.bjornvdlaan.testvalues.boxed.IntValueGenerator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

public class ListValueGeneratorTest {
    @Test
    void testBasicGeneration() {
        List<Integer> listValue = ListValueGenerator.of(IntValueGenerator.withDefault()).ofSize(10).get();
        assertThat(listValue).hasSize(10);
    }

    @Test
    void testWithCustomConfiguration() {
        List<Integer> listValue = ListValueGenerator
                .of(IntValueGenerator.with().between(1, 10))
                .ofSize(3)
                .withConfiguration(new TestValueConfiguration(new Random(123)))
                .get();
        assertThat(listValue).containsExactly(9, 6, 3);
    }
}
