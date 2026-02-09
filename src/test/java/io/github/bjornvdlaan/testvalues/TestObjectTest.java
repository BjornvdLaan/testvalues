package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestObjectTest {

    static class NoArgClass {
        String name;
        int value;

        NoArgClass() {}
    }

    static class ParameterizedClass {
        final String name;
        final int age;

        ParameterizedClass(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    static class ParentClass {
        String parentField;

        ParentClass() {}
    }

    static class ChildClass extends ParentClass {
        String childField;

        ChildClass() {}
    }

    static class NoDefaultConstructor {
        final String value;

        NoDefaultConstructor(String value) {
            this.value = value;
        }
    }

    @Test
    void withType_shouldCreateInstanceWithNoArgConstructor() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "test")
                .register(int.class, () -> 42)
                .build();

        NoArgClass result = TestObject.withType(NoArgClass.class, context).build();

        assertThat(result).isNotNull();
        assertThat(result.name).isEqualTo("test");
        assertThat(result.value).isEqualTo(42);
    }

    @Test
    void withType_shouldCreateInstanceWithParameterizedConstructor() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "Alice")
                .register(int.class, () -> 30)
                .build();

        ParameterizedClass result = TestObject.withType(ParameterizedClass.class, context).build();

        assertThat(result).isNotNull();
        assertThat(result.name).isEqualTo("Alice");
        assertThat(result.age).isEqualTo(30);
    }

    @Test
    void with_shouldOverrideField() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "default")
                .register(int.class, () -> 0)
                .build();

        NoArgClass result = TestObject.withType(NoArgClass.class, context)
                .with("name", "overridden")
                .build();

        assertThat(result.name).isEqualTo("overridden");
    }

    @Test
    void build_shouldPopulateAllFields() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "populated")
                .register(int.class, () -> 99)
                .build();

        NoArgClass result = TestObject.withType(NoArgClass.class, context).build();

        assertThat(result.name).isEqualTo("populated");
        assertThat(result.value).isEqualTo(99);
    }

    @Test
    void build_shouldWalkSuperclassHierarchy() {
        TestValuesContext context = TestValuesContext.builder()
                .register(String.class, () -> "filled")
                .build();

        ChildClass result = TestObject.withType(ChildClass.class, context).build();

        assertThat(result.childField).isEqualTo("filled");
        assertThat(result.parentField).isEqualTo("filled");
    }

    @Test
    void build_shouldThrowWhenNoConstructorAndNoContext() {
        assertThatThrownBy(() -> TestObject.withType(NoDefaultConstructor.class, null).build())
                .isInstanceOf(RuntimeException.class);
    }
}
