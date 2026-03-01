package io.github.bjornvdlaan.testvalues;

/**
 * Generates random boolean values.
 *
 * <pre>{@code
 * boolean flag      = TestBoolean.anyBoolean();
 * boolean likelyTrue = TestBoolean.anyBoolean(0.9);  // 90% chance of true
 * }</pre>
 */
public class TestBoolean {

    private TestBoolean() {}

    /**
     * Generates a random {@code boolean} with equal probability of {@code true} and {@code false}.
     *
     * @return {@code true} or {@code false} with 50% probability each
     */
    public static boolean anyBoolean() {
        return RandomSource.INSTANCE.nextBoolean();
    }

    /**
     * Generates a random {@code boolean} with the given probability of being {@code true}.
     *
     * <pre>{@code
     * boolean alwaysTrue  = TestBoolean.anyBoolean(1.0);
     * boolean alwaysFalse = TestBoolean.anyBoolean(0.0);
     * boolean usuallyTrue = TestBoolean.anyBoolean(0.8);
     * }</pre>
     *
     * @param probabilityOfTrue probability of returning {@code true}, in the range [0.0, 1.0]
     * @return {@code true} with the given probability, {@code false} otherwise
     */
    public static boolean anyBoolean(double probabilityOfTrue) {
        return RandomSource.INSTANCE.nextDouble() < probabilityOfTrue;
    }
}
