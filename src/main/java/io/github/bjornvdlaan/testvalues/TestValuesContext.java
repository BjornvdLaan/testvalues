package io.github.bjornvdlaan.testvalues;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A scoped registry of value generators for domain-specific types.
 *
 * <p>Contexts support hierarchical inheritance: a child context delegates to its
 * parent for any type it has not registered itself, enabling layered test setups
 * such as a base company context and a more specific per-feature child context.
 *
 * <p>Create contexts via {@link TestValues#builderWithDefaults()} (inherits all
 * built-in generators) or {@link #builder()} (empty context). Create child contexts
 * via {@link #childBuilder()}.
 *
 * <pre>{@code
 * // Shared base context (e.g. in a TestContext class)
 * TestValuesContext base = TestValues.builderWithDefaults()
 *     .register(Product.class, () -> new Product(...))
 *     .register(Customer.class, () -> new Customer(...))
 *     .build();
 *
 * // Child context for a specific test class
 * TestValuesContext vip = base.childBuilder()
 *     .register(Customer.class, () -> new Customer(...premiumEmail...))
 *     .build();
 *
 * // vip.anyOf(Product.class) still uses the base generator
 * // vip.anyOf(Customer.class) uses the overridden VIP generator
 * }</pre>
 */
public class TestValuesContext {
    private final TestValuesContext parent;
    private final Map<Class<?>, Supplier<?>> generators = new HashMap<>();
    private final Map<Class<?>, Function<List<?>, ?>> collectionFactory = new HashMap<>();

    TestValuesContext(TestValuesContext parent) {
        this.parent = parent;
    }

    /**
     * Registers a generator for the given type, replacing any existing generator
     * for that type in this context (parent generators are not affected).
     *
     * @param <T>       the type to register
     * @param clazz     the class to associate with the generator
     * @param generator a supplier that produces instances of {@code T}
     * @return this context (for chaining)
     */
    public <T> TestValuesContext register(Class<T> clazz, Supplier<T> generator) {
        generators.put(clazz, generator);
        return this;
    }

    /**
     * Removes the generator for the given type from this context.
     * Parent generators for the same type are unaffected and will still be used.
     *
     * @param <T>   the type to unregister
     * @param clazz the class whose generator should be removed
     * @return this context (for chaining)
     */
    public <T> TestValuesContext unregister(Class<T> clazz) {
        generators.remove(clazz);
        return this;
    }

    /**
     * Returns {@code true} if this context or any ancestor has a generator for
     * the given type.
     *
     * @param clazz the class to check
     * @return {@code true} if a generator is available; {@code false} otherwise
     */
    public boolean hasGenerator(Class<?> clazz) {
        return generators.containsKey(clazz) ||
               (parent != null && parent.hasGenerator(clazz));
    }

    /**
     * Registers a collection factory for the given collection type.
     *
     * <p>A collection factory converts a {@code List<?}} of elements into the
     * target collection type (e.g. {@code Set::copyOf} for {@link java.util.Set}).
     *
     * @param <C>             the collection type
     * @param collectionClass the collection class to associate with the factory
     * @param factory         a function that converts a list of elements to the target type
     * @return this context (for chaining)
     */
    public <C> TestValuesContext registerCollectionFactory(Class<C> collectionClass, Function<List<?>, C> factory) {
        collectionFactory.put(collectionClass, factory);
        return this;
    }

    /**
     * Returns {@code true} if this context or any ancestor has a collection factory
     * for the given collection type.
     *
     * @param <C>             the collection type
     * @param collectionClass the collection class to check
     * @return {@code true} if a factory is available; {@code false} otherwise
     */
    public <C> boolean hasCollectionFactory(Class<C> collectionClass) {
        return collectionFactory.containsKey(collectionClass) ||
                (parent != null && parent.hasCollectionFactory(collectionClass));
    }

    /**
     * Creates a new empty {@link TestValuesContextBuilder} with no parent.
     *
     * @return a new builder
     */
    public static TestValuesContextBuilder builder() {
        return new TestValuesContextBuilder();
    }

    /**
     * Creates a {@link TestValuesContextBuilder} whose built context will be a
     * child of this context, inheriting all generators registered here.
     *
     * @return a builder pre-configured with this context as parent
     */
    public TestValuesContextBuilder childBuilder() {
        return new TestValuesContextBuilder().withParent(this);
    }

    /**
     * Generates a random value of the given type using this context.
     *
     * <p>Resolution order:
     * <ol>
     *   <li>Generator registered in this context for the exact type</li>
     *   <li>Generator inherited from the parent context (recursively)</li>
     *   <li>If the type is an enum, a random constant is selected</li>
     *   <li>Reflection-based instantiation via {@link TestObject}</li>
     * </ol>
     *
     * @param <T>  the type to generate
     * @param type the class of the type to generate
     * @return a randomly generated instance; never {@code null} unless the
     *         registered generator itself returns {@code null}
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

    /**
     * Generates a value of the given type that may be {@code null}.
     *
     * @param <T>             the type to generate
     * @param type            the class of the type to generate
     * @param nullProbability probability of returning {@code null}, in the range [0.0, 1.0]
     * @return a randomly generated instance, or {@code null} with the given probability
     */
    public <T> T anyNullableOf(Class<T> type, double nullProbability) {
        return RandomSource.INSTANCE.nextDouble() < nullProbability ? null : anyOf(type);
    }

    /**
     * Generates a collection of the given type containing randomly generated elements.
     *
     * <p>A collection factory for {@code collectionClass} must be registered in this
     * context or an ancestor, otherwise an exception is thrown.
     *
     * @param <C>             the collection type
     * @param <T>             the element type
     * @param collectionClass the collection class (e.g. {@link java.util.Set})
     * @param elementClass    the class of elements to generate
     * @param minSize         minimum number of elements (inclusive)
     * @param maxSize         maximum number of elements (inclusive)
     * @return a randomly populated collection
     * @throws IllegalArgumentException if no factory is registered for {@code collectionClass}
     */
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
     * Generates a {@link Map} with the given number of entries, using this context
     * to generate both keys and values.
     *
     * @param <K>        the key type
     * @param <V>        the value type
     * @param size       the exact number of entries
     * @param keyClass   the class of keys to generate
     * @param valueClass the class of values to generate
     * @return a map with {@code size} unique-key entries
     * @throws IllegalStateException if unique keys cannot be generated after 100 attempts
     */
    public <K, V> Map<K, V> anyMapOf(int size, Class<K> keyClass, Class<V> valueClass) {
        Map<K, V> map = new HashMap<>();
        Set<K> usedKeys = new HashSet<>();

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
