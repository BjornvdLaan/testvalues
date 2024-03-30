package io.github.bjornvdlaan.testvalues.collections;

import io.github.bjornvdlaan.testvalues.TestValueConfiguration;
import io.github.bjornvdlaan.testvalues.boxed.TestInteger;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

public class TestListTest {
    @Test
    void testBasicGeneration() {
        List<Integer> listValue = TestList
                .of(TestInteger.with())
                .ofSize(10)
                .get();

        assertThat(listValue).hasSize(10);
    }

    @Test
    void testWithCustomConfiguration() {
        TestValueConfiguration configuration = TestValueConfiguration
                .defaultConfiguration()
                .withSourceOfRandomness(new Random(123));

        List<Integer> listValue = TestList
                .of(TestInteger.with().between(1, 10))
                .ofSize(3)
                .withConfiguration(configuration)
                .get();

        assertThat(listValue).containsExactly(9, 6, 3);
    }
}
