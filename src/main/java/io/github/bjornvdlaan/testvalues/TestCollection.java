package io.github.bjornvdlaan.testvalues;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TestCollection {
    public static <T> List<T> anyListOf(int minSize, int maxSize, Class<T> clazz) {
        return anyListOf(TestNumber.anyInt(minSize, maxSize + 1), clazz, null);
    }

    // Internal methods that accept context
    static <T> List<T> anyListOf(int size, Class<T> clazz, TestValuesContext context) {
        return Stream.generate(() -> context != null ? context.anyOf(clazz) : TestValues.anyOf(clazz))
                .limit(size)
                .collect(Collectors.toList());
    }
}
