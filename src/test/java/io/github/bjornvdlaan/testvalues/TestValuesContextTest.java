package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

class TestValuesContextTest {

    @Test
    void register_shouldStoreGenerator() {
        TestValuesContext context = TestValuesContext.builder().build();
        
        context.register(String.class, () -> "fixed-value");
        
        assertThat(context.hasGenerator(String.class)).isTrue();
        assertThat(context.anyOf(String.class)).isEqualTo("fixed-value");
    }

    @Test
    void unregister_shouldRemoveGenerator() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "test")
                .build();
        
        context.unregister(String.class);
        
        assertThat(context.hasGenerator(String.class)).isFalse();
    }

    @Test
    void hasGenerator_shouldCheckParentContext() {
        TestValuesContext parent = TestValuesContext.builder()
                .register(String.class, () -> "parent")
                .build();
        
        TestValuesContext child = TestValuesContext.builder()
                .withParent(parent)
                .build();
        
        assertThat(child.hasGenerator(String.class)).isTrue();
    }

    @Test
    void anyOf_shouldUseParentGenerator() {
        TestValuesContext parent = TestValuesContext.builder()
                .register(String.class, () -> "from-parent")
                .build();
        
        TestValuesContext child = TestValuesContext.builder()
                .withParent(parent)
                .build();
        
        assertThat(child.anyOf(String.class)).isEqualTo("from-parent");
    }

    @Test
    void anyOf_shouldPreferChildGeneratorOverParent() {
        TestValuesContext parent = TestValuesContext.builder()
                .register(String.class, () -> "parent")
                .build();
        
        TestValuesContext child = TestValuesContext.builder()
                .withParent(parent)
                .register(String.class, () -> "child")
                .build();
        
        assertThat(child.anyOf(String.class)).isEqualTo("child");
    }

    @Test
    void anyOf_shouldHandleEnums() {
        TestValuesContext context = TestValuesContext.builder().build();
        
        TestEnum result = context.anyOf(TestEnum.class);
        
        assertThat(result).isIn(TestEnum.values());
    }

    @Test
    void anyOf_shouldBuildObjectsWithoutGenerator() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "test-name")
                .register(int.class, () -> 42)
                .build();
        
        SimpleTestClass result = context.anyOf(SimpleTestClass.class);
        
        assertThat(result).isNotNull();
        assertThat(result.name).isEqualTo("test-name");
        assertThat(result.age).isEqualTo(42);
    }

    @Test
    void anyNullableOf_shouldReturnNullBasedOnProbability() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "value")
                .build();
        
        // With 100% probability, should always be null
        for (int i = 0; i < 10; i++) {
            assertThat(context.anyNullableOf(String.class, 1.0)).isNull();
        }
        
        // With 0% probability, should never be null
        for (int i = 0; i < 10; i++) {
            assertThat(context.anyNullableOf(String.class, 0.0)).isNotNull();
        }
    }

    @Test
    void anyCollectionOf_shouldGenerateListWithCustomFactory() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "item")
                .registerCollectionFactory(List.class, List::copyOf)
                .build();
        
        List<String> result = context.anyCollectionOf(List.class, String.class, 3, 3);
        
        assertThat(result).hasSize(3);
        assertThat(result).allMatch(s -> s.equals("item"));
    }

    @Test
    void anyCollectionOf_shouldGenerateSizeInRange() {
        TestValuesContext context = TestValuesContext.builder()
                .register(Integer.class, () -> 1)
                .registerCollectionFactory(List.class, ArrayList::new)
                .build();
        
        List<Integer> result = context.anyCollectionOf(List.class, Integer.class, 5, 10);
        
        assertThat(result.size()).isBetween(5, 10);
    }

    @Test
    void anyCollectionOf_shouldThrowWhenNoFactory() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "test")
                .build();

        assertThatThrownBy(() -> context.anyCollectionOf(List.class, String.class, 1, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No generator registered for type");
    }

    @Test
    void hasCollectionFactory_shouldCheckParent() {
        TestValuesContext parent = TestValuesContext.builder()
                .registerCollectionFactory(List.class, List::copyOf)
                .build();
        
        TestValuesContext child = TestValuesContext.builder()
                .withParent(parent)
                .build();
        
        assertThat(child.hasCollectionFactory(List.class)).isTrue();
    }

    @Test
    void anyMapOf_shouldGenerateMapWithUniqueKeys() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> UUID.randomUUID().toString())
                .register(Integer.class, () -> 42)
                .build();
        
        Map<String, Integer> result = context.anyMapOf(10, String.class, Integer.class);
        
        assertThat(result).hasSize(10);
        assertThat(result.values()).allMatch(v -> v == 42);
    }

    @Test
    void anyMapOf_shouldThrowExceptionWhenCannotGenerateUniqueKeys() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "same-key") // Always same key
                .register(Integer.class, () -> 1)
                .build();
        
        assertThatThrownBy(() -> context.anyMapOf(10, String.class, Integer.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unable to generate unique keys");
    }

    @Test
    void childBuilder_shouldCreateBuilderWithParent() {
        TestValuesContext parent = TestValuesContext.builder()
                .register(String.class, () -> "parent")
                .build();
        
        TestValuesContext child = parent.childBuilder()
                .register(Integer.class, () -> 99)
                .build();
        
        assertThat(child.anyOf(String.class)).isEqualTo("parent");
        assertThat(child.anyOf(Integer.class)).isEqualTo(99);
    }

    // Test helpers
    private enum TestEnum {
        VALUE_A, VALUE_B, VALUE_C
    }

    private static class SimpleTestClass {
        final String name;
        final int age;

        SimpleTestClass(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }
}