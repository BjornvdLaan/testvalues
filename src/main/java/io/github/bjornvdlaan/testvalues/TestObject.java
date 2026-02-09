package io.github.bjornvdlaan.testvalues;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

class TestObject<T> {
    private final Class<T> clazz;
    private final TestValuesContext context;
    private final Map<String, Object> overrides = new HashMap<>();

    private TestObject(Class<T> clazz, TestValuesContext context) {
        this.clazz = clazz;
        this.context = context;
    }

    /**
     * Start building an object with this context.
     *
     * <p>Additional field overrides can be added via {@link TestObject#with}, after which the object is
     * built by calling {@link TestObject#build}</p>
     */
    public static <T> TestObject<T> withType(Class<T> clazz, TestValuesContext context) {
        return new TestObject<>(clazz, context);
    }

    /**
     * Override a specific field value.
     */
    public TestObject<T> with(String fieldName, Object value) {
        overrides.put(fieldName, value);
        return this;
    }

    /**
     * Build the instance.
     *
     * <p>If context contains a generator of type T then this generator is used as the base for the new instance.
     * Otherwise, the method tries to create a new instance. In both cases, the defined overrides are applied.
     */
    public T build() {
        try {
            Supplier<T> generator = hasContext() ? context.getGenerator(clazz) : null;

            if (generator != null) {
                T instance = generator.get();
                applyOverrides(instance);
                return instance;
            }

            T instance = createInstance();
            populateFields(instance);
            applyOverrides(instance);
            return instance;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create instance of " + clazz.getName(), e);
        }
    }

    private boolean hasContext() {
        return context != null;
    }

    private T createInstance() throws Exception {
        try {
            // First, see if there's a no-arg constructor.
            Constructor<T> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (NoSuchMethodException e) {
            if (!hasContext()) {
                throw new RuntimeException("Context must be provided to create instance if no-arg constructor is not available");
            }

            Constructor<?> constructor = getConstructor();
            Object[] params = new Object[constructor.getParameterCount()];
            Class<?>[] paramTypes = constructor.getParameterTypes();

            for (int i = 0; i < params.length; i++) {
                params[i] = context.anyOf(paramTypes[i]);
            }

            @SuppressWarnings("unchecked")
            T instance = (T) constructor.newInstance(params);
            return instance;
        }
    }

    private Constructor<?> getConstructor() {
        // TODO Improve this constructor selection logic. The getDeclaredConstructors method gives an array
        //  in no particular order, so its behaviour is not stable.
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        if (constructors.length == 0) {
            throw new RuntimeException("No constructors found for " + clazz.getName());
        }
        Constructor<?> constructor = constructors[0];
        constructor.setAccessible(true);
        return constructor;
    }

    private void populateFields(T instance) throws IllegalAccessException {
        // TODO Is this method necessary? Constructor should construct a valid object state.

        Class<?> currentClass = clazz;

        // Populate all non-final, non-static fields of the instance class and its superclasses
        // using the generateValue method.
        while (currentClass != null && currentClass != Object.class) {
            for (Field field : currentClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) ||
                        Modifier.isFinal(field.getModifiers())) {
                    continue;
                }

                if (!overrides.containsKey(field.getName())) {
                    field.setAccessible(true);
                    Object value = context.anyOf(field.getType());
                    field.set(instance, value);
                }
            }
            currentClass = currentClass.getSuperclass();
        }
    }

    private void applyOverrides(T instance) throws IllegalAccessException {
        for (Map.Entry<String, Object> entry : overrides.entrySet()) {
            Field field = findField(clazz, entry.getKey());
            if (field == null) {
                throw new IllegalArgumentException(
                        "Field '" + entry.getKey() + "' not found in " + clazz.getName());
            }
            field.setAccessible(true);
            field.set(instance, entry.getValue());
        }
    }

    private Field findField(Class<?> clazz, String fieldName) {
        Class<?> currentClass = clazz;
        while (currentClass != null && currentClass != Object.class) {
            try {
                return currentClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                currentClass = currentClass.getSuperclass();
            }
        }
        return null;
    }
}
