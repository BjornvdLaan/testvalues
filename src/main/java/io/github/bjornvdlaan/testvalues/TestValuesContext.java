package io.github.bjornvdlaan.testvalues;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TestValuesContext {
    private final TestValuesContext parent;
    private final Map<Class<?>, Supplier<?>> generators = new HashMap<>();
    private final Map<Class<?>, Function<List<?>, ?>> collectionFactory = new HashMap<>();

    TestValuesContext(TestValuesContext parent) {
        this.parent = parent;
    }

    /**
     * Register a custom generator.
     */
    public <T> TestValuesContext register(Class<T> clazz, Supplier<T> generator) {
        generators.put(clazz, generator);
        return this;
    }

    /**
     * Remove a custom generator.
     */
    public <T> TestValuesContext unregister(Class<T> clazz) {
        generators.remove(clazz);
        return this;
    }

    /**
     * Check if a custom generator exists.
     */
    public boolean hasGenerator(Class<?> clazz) {
        return generators.containsKey(clazz) ||
               (parent != null && parent.hasGenerator(clazz));
    }

    /**
     * Register a custom collection factory.
     */
    public <C> TestValuesContext registerCollectionFactory(Class<C> collectionClass, Function<List<?>, C> factory) {
        collectionFactory.put(collectionClass, factory);
        return this;
    }

    // TODO: unregister collection factory

    /**
     * Check if a custom collection factory exists.
     */
    public <C> boolean hasCollectionFactory(Class<C> collectionClass) {
        return collectionFactory.containsKey(collectionClass) ||
                (parent != null && parent.hasCollectionFactory(collectionClass));
    }

    /**
     * Create a new builder for constructing a context.
     */
    public static TestValuesContextBuilder builder() {
        return new TestValuesContextBuilder();
    }

    /**
     * Create a child context using a builder.
     */
    public TestValuesContextBuilder childBuilder() {
        return new TestValuesContextBuilder().withParent(this);
    }

    /**
     *
     * @param type
     * @return
     * @param <T>
     */
    @SuppressWarnings("unchecked")
    public <T> T anyOf(Class<T> type) {
        if (hasGenerator(type)) {
            Supplier<T> generator = getGenerator(type);
            if (generator != null) {
                return generator.get();
            }
        }

        if (type.isEnum()) {
            return (T) TestEnum.anyEnum((Class<Enum>) type);
        }

        return TestObject.withType(type, this).build();
    }

    public <T> T anyNullableOf(Class<T> type, double nullProbability) {
        return RandomSource.INSTANCE.nextDouble() < nullProbability ? null : anyOf(type);
    }

    public <C, T> C anyCollectionOf(Class<C> collectionClass, Class<T> elementClass, int minSize, int maxSize) {
        List<T> elements = anyListOf(minSize, maxSize, elementClass);
        if (hasCollectionFactory(collectionClass)) {
            Function<List<?>, C> collectionGenerator = getCollectionFactory(collectionClass);
            if (collectionGenerator != null) {
                return collectionGenerator.apply(elements);
            }
        }

        throw new IllegalArgumentException("No generator registered for type %s".formatted(collectionClass.getSimpleName()));
    }

    private <T> List<T> anyListOf(int minSize, int maxSize, Class<T> clazz) {
        int size = TestNumber.anyInt(minSize, maxSize + 1);
        return Stream.generate(() -> anyOf(clazz))
                .limit(size)
                .collect(Collectors.toList());
    }

    /**
     * Generate a map using this context.
     */
    public <K, V> Map<K, V> anyMapOf(int size, Class<K> keyClass, Class<V> valueClass) {
        Map<K, V> map = new HashMap<>();
        Set<K> usedKeys = new HashSet<>();

        // TODO improve this attempts-based way somehow
        for (int i = 0; i < size; i++) {
            K key;
            int attempts = 0;
            do {
                key = anyOf(keyClass);
                if (attempts++ > 100) {
                    throw new IllegalStateException(
                            "Unable to generate unique keys for " + keyClass.getName() +
                                    " after 100 attempts. Consider using a different key type or smaller size.");
                }
            } while (!usedKeys.add(key));

            map.put(key, anyOf(valueClass));
        }

        return map;
    }

    @SuppressWarnings("unchecked")
    <T> Supplier<T> getGenerator(Class<T> clazz) {
        Supplier<?> generator = generators.get(clazz);
        if (generator != null) {
            return (Supplier<T>) generator;
        }

        if (parent != null) {
            return parent.getGenerator(clazz);
        }

        return null;
    }

    @SuppressWarnings("unchecked")
    <C> Function<List<?>, C> getCollectionFactory(Class<C> collectionClass) {
        Function<List<?>, ?> factory = collectionFactory.get(collectionClass);
        if (factory != null) {
            return (Function<List<?>, C>) factory;
        }

        if (parent != null) {
            return parent.getCollectionFactory(collectionClass);
        }

        return null;
    }
}