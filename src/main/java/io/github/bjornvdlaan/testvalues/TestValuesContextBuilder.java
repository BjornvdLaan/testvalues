package io.github.bjornvdlaan.testvalues;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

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
     * Set the parent context for hierarchical inheritance.
     */
    public TestValuesContextBuilder withParent(TestValuesContext parent) {
        this.parent = parent;
        return this;
    }

    /**
     * Register a custom generator.
     */
    public <T> TestValuesContextBuilder register(Class<T> clazz, Supplier<T> generator) {
        registrations.add(new Registration<>(clazz, generator));
        return this;
    }

    /**
     * Register a custom collection factory.
     */
    public <C> TestValuesContextBuilder registerCollectionFactory(
            Class<C> collectionClass,
            Function<List<?>, C> factory) {
        collectionRegistrations.add(new CollectionRegistration<>(collectionClass, factory));
        return this;
    }

    /**
     * Build the context with all registered generators and factories.
     */
    public TestValuesContext build() {
        TestValuesContext context = new TestValuesContext(parent);

        // Apply all registrations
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