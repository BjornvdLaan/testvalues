package io.github.bjornvdlaan.testvalues;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fluent builder for constructing a {@link TestValuesContext}.
 *
 * <p>Obtain an instance via {@link TestValuesContext#builder()} (empty context)
 * or {@link TestValues#builderWithDefaults()} (inherits built-in generators).
 *
 * <pre>{@code
 * TestValuesContext ctx = TestValues.builderWithDefaults()
 *     .register(Product.class, () -> new Product(
 *         UUID.randomUUID().toString(),
 *         TestString.anyString(10),
 *         TestNumber.anyDouble(0.01, 999.99),
 *         TestValues.anyEnum(Category.class),
 *         TestNumber.anyInt(1, 100)
 *     ))
 *     .register(Customer.class, () -> new Customer(...))
 *     .build();
 * }</pre>
 */
public class TestValuesContextBuilder {
    private TestValuesContext parent;
    private final List<Registration<?>> registrations = new ArrayList<>();
    private final List<CollectionRegistration<?>> collectionRegistrations = new ArrayList<>();

    TestValuesContextBuilder() {
        // package-private constructor
    }

    private record Registration<T>(Class<T> clazz, Supplier<T> generator) { }

    private record CollectionRegistration<C>(Class<C> collectionClass, Function<List<?>, C> factory) { }

    /**
     * Sets the parent context. The built context will delegate to this parent for
     * any type not registered on the builder itself.
     *
     * @param parent the parent context; may be {@code null} for a root context
     * @return this builder
     */
    public TestValuesContextBuilder withParent(TestValuesContext parent) {
        this.parent = parent;
        return this;
    }

    /**
     * Registers a generator for the given type.
     *
     * <p>If the parent context also has a generator for this type, the generator
     * registered here takes precedence in the built context.
     *
     * @param <T>       the type to register
     * @param clazz     the class to associate with the generator
     * @param generator a supplier that produces instances of {@code T}
     * @return this builder
     */
    public <T> TestValuesContextBuilder register(Class<T> clazz, Supplier<T> generator) {
        registrations.add(new Registration<>(clazz, generator));
        return this;
    }

    /**
     * Registers a collection factory for the given collection type.
     *
     * @param <C>             the collection type
     * @param collectionClass the collection class (e.g. {@link java.util.Set})
     * @param factory         a function that converts a {@code List<?>} of elements
     *                        into the target collection type
     * @return this builder
     */
    public <C> TestValuesContextBuilder registerCollectionFactory(
            Class<C> collectionClass,
            Function<List<?>, C> factory) {
        collectionRegistrations.add(new CollectionRegistration<>(collectionClass, factory));
        return this;
    }

    /**
     * Builds and returns the configured {@link TestValuesContext}.
     *
     * @return a new {@link TestValuesContext} with all registered generators and factories
     */
    public TestValuesContext build() {
        TestValuesContext context = new TestValuesContext(parent);

        for (Registration<?> reg : registrations) {
            applyRegistration(context, reg);
        }

        for (CollectionRegistration<?> reg : collectionRegistrations) {
            applyCollectionRegistration(context, reg);
        }

        return context;
    }

    private <T> void applyRegistration(TestValuesContext context, Registration<T> registration) {
        context.register(
                registration.clazz,
                registration.generator
        );
    }

    private <C> void applyCollectionRegistration(
            TestValuesContext context,
            CollectionRegistration<C> registration) {
        context.registerCollectionFactory(
                registration.collectionClass,
                registration.factory
        );
    }
}
