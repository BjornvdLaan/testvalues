package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

class TestValuesContextBuilderTest {

    @Test
    void build_shouldCreateEmptyContext() {
        TestValuesContext context = TestValuesContext.builder().build();
        
        assertThat(context).isNotNull();
        assertThat(context.hasGenerator(String.class)).isFalse();
    }

    @Test
    void register_shouldAddGenerator() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "test")
                .build();
        
        assertThat(context.anyOf(String.class)).isEqualTo("test");
    }

    @Test
    void register_shouldSupportMethodChaining() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "text")
                .register(Integer.class, () -> 42)
                .register(Boolean.class, () -> true)
                .build();
        
        assertThat(context.anyOf(String.class)).isEqualTo("text");
        assertThat(context.anyOf(Integer.class)).isEqualTo(42);
        assertThat(context.anyOf(Boolean.class)).isTrue();
    }

    @Test
    void withParent_shouldSetParentContext() {
        TestValuesContext parent = TestValuesContext.builder()
                .register(String.class, () -> "from-parent")
                .build();
        
        TestValuesContext child = TestValuesContext.builder()
                .withParent(parent)
                .build();
        
        assertThat(child.anyOf(String.class)).isEqualTo("from-parent");
    }

    @Test
    void withParent_shouldAllowOverridingParentGenerators() {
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
    void registerCollectionFactory_shouldAddFactory() {
        TestValuesContext context = TestValuesContext.builder()
                .register(Integer.class, () -> 5)
                .registerCollectionFactory(List.class, ArrayList::new)
                .build();
        
        List<Integer> result = context.anyCollectionOf(List.class, Integer.class, 3, 3);
        
        assertThat(result).hasSize(3);
        assertThat(result).isInstanceOf(ArrayList.class);
    }

    @Test
    void registerCollectionFactory_shouldSupportMethodChaining() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "item")
                .registerCollectionFactory(List.class, ArrayList::new)
                .registerCollectionFactory(Set.class, HashSet::new)
                .build();
        
        assertThat(context.hasCollectionFactory(List.class)).isTrue();
        assertThat(context.hasCollectionFactory(Set.class)).isTrue();
    }

    @Test
    void build_shouldSupportComplexHierarchy() {
        TestValuesContext grandparent = TestValuesContext.builder()
                .register(String.class, () -> "grandparent")
                .build();
        
        TestValuesContext parent = TestValuesContext.builder()
                .withParent(grandparent)
                .register(Integer.class, () -> 1)
                .build();
        
        TestValuesContext child = TestValuesContext.builder()
                .withParent(parent)
                .register(Boolean.class, () -> true)
                .build();
        
        assertThat(child.anyOf(String.class)).isEqualTo("grandparent");
        assertThat(child.anyOf(Integer.class)).isEqualTo(1);
        assertThat(child.anyOf(Boolean.class)).isTrue();
    }

    @Test
    void build_shouldAllowBuildingMultipleContextsFromSameBuilder() {
        TestValuesContextBuilder builder = TestValuesContext.builder()
                .register(String.class, () -> UUID.randomUUID().toString());
        
        TestValuesContext context1 = builder.build();
        TestValuesContext context2 = builder.build();
        
        // Different contexts
        assertThat(context1).isNotSameAs(context2);
        
        // But both have the same generator
        assertThat(context1.hasGenerator(String.class)).isTrue();
        assertThat(context2.hasGenerator(String.class)).isTrue();
    }

    @Test
    void build_shouldHandleEmptyParent() {
        TestValuesContext context = TestValuesContext.builder()
                .withParent(null)
                .register(String.class, () -> "test")
                .build();
        
        assertThat(context.anyOf(String.class)).isEqualTo("test");
    }
}