package io.github.bjornvdlaan.testvalues;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Generates random collections of values.
 *
 * <pre>{@code
 * List<String> names = TestCollection.anyListOf(3, 7, String.class);
 * }</pre>
 */
public class TestCollection {

    private TestCollection() {}

    /**
     * Generates a {@link List} of randomly generated elements of the given type,
     * with a random size in the range [{@code minSize}, {@code maxSize}].
     *
     * <p>Each element is generated using the default context, so the type must be
     * supported out of the box (primitives, strings, dates, UUIDs) or registered
     * via a custom {@link TestValuesContext}.
     *
     * @param <T>     the element type
     * @param minSize minimum number of elements (inclusive)
     * @param maxSize maximum number of elements (inclusive)
     * @param clazz   the class of elements to generate
     * @return a non-null list with a random number of elements in [{@code minSize}, {@code maxSize}]
     */
    public static <T> List<T> anyListOf(int minSize, int maxSize, Class<T> clazz) {
        return anyListOf(TestNumber.anyInt(minSize, maxSize + 1), clazz, null);
    }

    // Internal method that accepts an optional context for element generation
    static <T> List<T> anyListOf(int size, Class<T> clazz, TestValuesContext context) {
        return Stream.generate(() -> context != null ? context.anyOf(clazz) : TestValues.anyOf(clazz))
                .limit(size)
                .collect(Collectors.toList());
    }
}
