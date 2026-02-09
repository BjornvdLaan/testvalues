package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TestCollectionTest {

    @Test
    void anyListOf_shouldGenerateListInSizeRange() {
        for (int i = 0; i < 50; i++) {
            List<String> result = TestCollection.anyListOf(3, 7, String.class);

            assertThat(result.size()).isBetween(3, 7);
            assertThat(result).allSatisfy(s -> assertThat(s).isNotNull());
        }
    }

    @Test
    void anyListOf_withContext_shouldUseContextGenerators() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "ctx-value")
                .build();

        List<String> result = TestCollection.anyListOf(5, String.class, context);

        assertThat(result).hasSize(5);
        assertThat(result).allMatch(s -> s.equals("ctx-value"));
    }
}
