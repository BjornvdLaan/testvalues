package io.github.bjornvdlaan.testvalues;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class TestValues {
    private static final TestValuesContext DEFAULT_CONTEXT = getDefaultContext();

    private TestValues() {
        // utility class
    }

    public static <T> T anyOf(Class<T> type) {
        return getDefaultContext().anyOf(type);
    }

    @SafeVarargs
    public static <T> T anyOf(T... options) {
        if (options == null || options.length == 0) {
            throw new IllegalArgumentException("Must provide at least one option");
        }
        return options[RandomSource.INSTANCE.nextInt(options.length)];
    }

    public static <T> T anyNullableOf(Class<T> type) {
        return anyNullableOf(type, 0.1);
    }

    public static <T> T anyNullableOf(Class<T> type, double nullProbability) {
        return getDefaultContext().anyNullableOf(type, nullProbability);
    }

    public static String anyString() {
        return anyOf(String.class);
    }

    public static String anyString(int length) {
        return TestString.anyString(length);
    }

    public static String anyEmail() {
        return TestString.anyEmail();
    }

    public static int anyInt() {
        return TestNumber.anyInt();
    }

    public static int anyInt(int min, int max) {
        return TestNumber.anyInt(min, max);
    }

    public static long anyLong() {
        return TestNumber.anyLong();
    }

    public static double anyDouble() {
        return TestNumber.anyDouble();
    }

    public static boolean anyBoolean() {
        return TestBoolean.anyBoolean();
    }

    public static <T extends Enum<T>> T anyEnum(Class<T> enumClass) {
        return TestEnum.anyEnum(enumClass);
    }

    public static LocalDate anyLocalDate() {
        return TestDateTime.anyLocalDate();
    }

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
     * Create a new context builder with all default generators pre-registered.
     * Use this when you want to extend the defaults with your own custom generators.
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
