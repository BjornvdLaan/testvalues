package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

class TestValuesTest {

    @Test
    void anyOf_shouldGeneratePrimitiveTypes() {
        assertThat(TestValues.anyOf(String.class)).isNotNull();
        assertThat(TestValues.anyOf(Integer.class)).isNotNull();
        assertThat(TestValues.anyOf(int.class)).isNotNull();
        assertThat(TestValues.anyOf(Long.class)).isNotNull();
        assertThat(TestValues.anyOf(long.class)).isNotNull();
        assertThat(TestValues.anyOf(Double.class)).isNotNull();
        assertThat(TestValues.anyOf(double.class)).isNotNull();
        assertThat(TestValues.anyOf(Float.class)).isNotNull();
        assertThat(TestValues.anyOf(float.class)).isNotNull();
        assertThat(TestValues.anyOf(Boolean.class)).isNotNull();
        assertThat(TestValues.anyOf(boolean.class)).isNotNull();
        assertThat(TestValues.anyOf(Character.class)).isNotNull();
        assertThat(TestValues.anyOf(char.class)).isNotNull();
        assertThat(TestValues.anyOf(Byte.class)).isNotNull();
        assertThat(TestValues.anyOf(byte.class)).isNotNull();
        assertThat(TestValues.anyOf(Short.class)).isNotNull();
        assertThat(TestValues.anyOf(short.class)).isNotNull();
    }

    @Test
    void anyOf_shouldGenerateUUID() {
        UUID result = TestValues.anyOf(UUID.class);
        
        assertThat(result).isNotNull();
    }

    @Test
    void anyOf_shouldGenerateDateTimeTypes() {
        assertThat(TestValues.anyOf(LocalDate.class)).isNotNull();
        assertThat(TestValues.anyOf(LocalDateTime.class)).isNotNull();
        assertThat(TestValues.anyOf(Instant.class)).isNotNull();
    }

    @Test
    void anyOf_shouldGenerateDifferentStrings() {
        Set<String> strings = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            strings.add(TestValues.anyOf(String.class));
        }
        
        // Should generate many different strings (allowing some duplicates due to randomness)
        assertThat(strings.size()).isGreaterThan(90);
    }

    @Test
    void anyNullableOf_shouldReturnNullWithHighProbability() {
        int nullCount = 0;
        for (int i = 0; i < 100; i++) {
            if (TestValues.anyNullableOf(String.class, 0.9) == null) {
                nullCount++;
            }
        }
        
        // With 90% probability, expect roughly 90 nulls (allow some variance)
        assertThat(nullCount).isBetween(70, 100);
    }

    @Test
    void anyNullableOf_shouldReturnValueWithLowProbability() {
        int nullCount = 0;
        for (int i = 0; i < 100; i++) {
            if (TestValues.anyNullableOf(String.class, 0.1) == null) {
                nullCount++;
            }
        }
        
        // With 10% probability, expect roughly 10 nulls (allow some variance)
        assertThat(nullCount).isBetween(0, 30);
    }

    @Test
    void anyOf_shouldReturnOneOfOptions() {
        String result = TestValues.anyOf("A", "B", "C");
        
        assertThat(result).isIn("A", "B", "C");
    }

    @Test
    void anyOf_shouldDistributeRoughlyEvenly() {
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 0; i < 1000; i++) {
            String result = TestValues.anyOf("A", "B", "C");
            counts.merge(result, 1, Integer::sum);
        }
        
        // Each option should appear roughly 333 times (allow variance)
        assertThat(counts.get("A")).isBetween(250, 450);
        assertThat(counts.get("B")).isBetween(250, 450);
        assertThat(counts.get("C")).isBetween(250, 450);
    }

    @Test
    void anyOf_shouldThrowExceptionWhenEmpty() {
        assertThatThrownBy(() -> TestValues.anyOf())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Must provide at least one option");
    }

    @Test
    void anyOf_shouldThrowExceptionWhenNull() {
        assertThatThrownBy(() -> TestValues.anyOf((String[]) null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Must provide at least one option");
    }

    @Test
    void anyFrom_shouldReturnElementFromList() {
        List<String> list = Arrays.asList("X", "Y", "Z");
        
        String result = TestValues.anyFrom(list);
        
        assertThat(result).isIn("X", "Y", "Z");
    }

    @Test
    void anyFrom_shouldReturnElementFromSet() {
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3));
        
        Integer result = TestValues.anyFrom(set);
        
        assertThat(result).isIn(1, 2, 3);
    }

    @Test
    void anyFrom_shouldThrowExceptionWhenEmpty() {
        assertThatThrownBy(() -> TestValues.anyFrom(Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Collection must not be empty");
    }
}