package io.github.bjornvdlaan.testvalues;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Entry point for generating random test values.
 *
 * <p>All methods are static and use a default context that covers Java primitives,
 * wrappers, strings, dates, UUIDs, and standard collections. For domain-specific
 * types, create a custom {@link TestValuesContext} via {@link #builderWithDefaults()}.
 *
 * <pre>{@code
 * // Primitives
 * int age       = TestValues.anyInt(18, 80);
 * double price  = TestValues.anyDouble();
 * String email  = TestValues.anyEmail();
 * boolean flag  = TestValues.anyBoolean();
 *
 * // Enums
 * Status status = TestValues.anyEnum(Status.class);
 *
 * // Registered domain types
 * TestValuesContext ctx = TestValues.builderWithDefaults()
 *     .register(Product.class, () -> new Product(...))
 *     .build();
 * Product p = ctx.anyOf(Product.class);
 * }</pre>
 */
public class TestValues {
    private static final TestValuesContext DEFAULT_CONTEXT = getDefaultContext();

    private TestValues() {
        // utility class
    }

    /**
     * Generates a random value of the given type using the default context.
     *
     * <p>Works out of the box for all Java primitives, wrappers, {@link String},
     * {@link UUID}, {@link LocalDate}, {@link LocalDateTime}, {@link Instant},
     * and standard collection interfaces. For custom domain types, use
     * {@link #builderWithDefaults()} to register a generator and call
     * {@link TestValuesContext#anyOf(Class)} instead.
     *
     * @param <T>  the type to generate
     * @param type the class of the type to generate
     * @return a randomly generated instance; never {@code null}
     */
    public static <T> T anyOf(Class<T> type) {
        return getDefaultContext().anyOf(type);
    }

    /**
     * Picks one value at random from the supplied options.
     *
     * <pre>{@code
     * String tld = TestValues.anyOf("com", "org", "net");
     * }</pre>
     *
     * @param <T>     the type of the options
     * @param options two or more values to choose from
     * @return one of the supplied values chosen at random
     * @throws IllegalArgumentException if {@code options} is null or empty
     */
    @SafeVarargs
    public static <T> T anyOf(T... options) {
        if (options == null || options.length == 0) {
            throw new IllegalArgumentException("Must provide at least one option");
        }
        return options[RandomSource.INSTANCE.nextInt(options.length)];
    }

    /**
     * Generates a value of the given type that may be {@code null}, using a
     * default null probability of 10%.
     *
     * @param <T>  the type to generate
     * @param type the class of the type to generate
     * @return a randomly generated instance, or {@code null} with 10% probability
     */
    public static <T> T anyNullableOf(Class<T> type) {
        return anyNullableOf(type, 0.1);
    }

    /**
     * Generates a value of the given type that may be {@code null}.
     *
     * <pre>{@code
     * // Always null
     * String s = TestValues.anyNullableOf(String.class, 1.0);
     * // Never null
     * String s = TestValues.anyNullableOf(String.class, 0.0);
     * }</pre>
     *
     * @param <T>             the type to generate
     * @param type            the class of the type to generate
     * @param nullProbability probability of returning {@code null}, in the range [0.0, 1.0]
     * @return a randomly generated instance, or {@code null} with the given probability
     */
    public static <T> T anyNullableOf(Class<T> type, double nullProbability) {
        return getDefaultContext().anyNullableOf(type, nullProbability);
    }

    /**
     * Generates a random 10-character alphanumeric string.
     *
     * @return a non-null, non-empty random string
     */
    public static String anyString() {
        return anyOf(String.class);
    }

    /**
     * Generates a random alphanumeric string of exactly the given length.
     *
     * @param length the exact number of characters
     * @return a non-null string of the specified length
     */
    public static String anyString(int length) {
        return TestString.anyString(length);
    }

    /**
     * Generates a random email address in the form {@code xxxxxxxx@xxxxxxxxxx.tld}.
     *
     * @return a non-null string that contains {@code @} and a domain
     */
    public static String anyEmail() {
        return TestString.anyEmail();
    }

    /**
     * Generates a random {@code int} across the full {@code int} range.
     *
     * @return a random integer
     */
    public static int anyInt() {
        return TestNumber.anyInt();
    }

    /**
     * Generates a random {@code int} in the range [{@code min}, {@code max}).
     *
     * @param min lower bound (inclusive)
     * @param max upper bound (exclusive)
     * @return a random integer in [{@code min}, {@code max})
     * @throws IllegalArgumentException if {@code min >= max}
     */
    public static int anyInt(int min, int max) {
        return TestNumber.anyInt(min, max);
    }

    /**
     * Generates a random {@code long} across the full {@code long} range.
     *
     * @return a random long
     */
    public static long anyLong() {
        return TestNumber.anyLong();
    }

    /**
     * Generates a random {@code double} in the range [0.0, 1.0).
     *
     * @return a random double
     */
    public static double anyDouble() {
        return TestNumber.anyDouble();
    }

    /**
     * Generates a random {@code boolean}.
     *
     * @return {@code true} or {@code false} with equal probability
     */
    public static boolean anyBoolean() {
        return TestBoolean.anyBoolean();
    }

    /**
     * Picks a random constant from the given enum type.
     *
     * <pre>{@code
     * OrderStatus status = TestValues.anyEnum(OrderStatus.class);
     * }</pre>
     *
     * @param <T>       the enum type
     * @param enumClass the enum class
     * @return a random enum constant
     */
    public static <T extends Enum<T>> T anyEnum(Class<T> enumClass) {
        return TestEnum.anyEnum(enumClass);
    }

    /**
     * Generates a random {@link LocalDate} between 1970-01-01 and 2030-12-31.
     *
     * @return a random date
     */
    public static LocalDate anyLocalDate() {
        return TestDateTime.anyLocalDate();
    }

    /**
     * Picks a random element from the given collection.
     *
     * <pre>{@code
     * List<String> names = List.of("Alice", "Bob", "Carol");
     * String name = TestValues.anyFrom(names);
     * }</pre>
     *
     * @param <T>        the element type
     * @param collection a non-null, non-empty collection
     * @return a randomly chosen element
     * @throws IllegalArgumentException if the collection is null or empty
     */
    public static <T> T anyFrom(Collection<T> collection) {
        if (collection == null || collection.isEmpty()) {
            throw new IllegalArgumentException("Collection must not be empty");
        }
        int index = RandomSource.INSTANCE.nextInt(collection.size());
        if (collection instanceof List) {
            return ((List<T>) collection).get(index);
        }
        return collection.stream().skip(index).findFirst().orElseThrow();
    }

    /**
     * Creates a new {@link TestValuesContextBuilder} pre-loaded with all default
     * generators (primitives, strings, dates, UUIDs, collections).
     *
     * <p>Use this as the starting point when you want to add or override generators
     * for your own domain types without losing the built-in defaults.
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
     *     .build();
     * }</pre>
     *
     * @return a builder that inherits all default generators
     */
    public static TestValuesContextBuilder builderWithDefaults() {
        return TestValuesContext.builder().withParent(DEFAULT_CONTEXT);
    }

    private static TestValuesContext getDefaultContext() {
        return TestValuesContext.builder()
                // Primitives & Wrappers
                .register(String.class, () -> TestString.stringWith().exactLength(10).alphanumeric().get())
                .register(Integer.class, TestNumber::anyInt)
                .register(int.class, TestNumber::anyInt)
                .register(Long.class, TestNumber::anyLong)
                .register(long.class, TestNumber::anyLong)
                .register(Double.class, TestNumber::anyDouble)
                .register(double.class, TestNumber::anyDouble)
                .register(Float.class, TestNumber::anyFloat)
                .register(float.class, TestNumber::anyFloat)
                .register(Boolean.class, TestBoolean::anyBoolean)
                .register(boolean.class, TestBoolean::anyBoolean)
                .register(Character.class, () -> (char) TestNumber.anyInt(65, 91))
                .register(char.class, () -> (char) TestNumber.anyInt(65, 91))
                .register(Byte.class, () -> (byte) TestNumber.anyInt(0, 256))
                .register(byte.class, () -> (byte) TestNumber.anyInt(0, 256))
                .register(Short.class, () -> (short) TestNumber.anyInt())
                .register(short.class, () -> (short) TestNumber.anyInt())
                .register(UUID.class, UUID::randomUUID)

                // Date / Time
                .register(LocalDate.class, TestDateTime::anyLocalDate)
                .register(LocalDateTime.class, TestDateTime::anyLocalDateTime)
                .register(Instant.class, TestDateTime::anyInstant)

                // Collections
                .registerCollectionFactory(List.class, List::copyOf)
                .registerCollectionFactory(ArrayList.class, ArrayList::new)
                .registerCollectionFactory(Set.class, Set::copyOf)
                .registerCollectionFactory(HashSet.class, HashSet::new)

                .build();
    }
}
