package io.github.bjornvdlaan.testvalues;

/**
 * Generates random numeric values.
 *
 * <p>All methods are static. Range parameters follow the convention
 * {@code [min, max)} — {@code min} is inclusive, {@code max} is exclusive.
 *
 * <pre>{@code
 * int  age   = TestNumber.anyInt(18, 65);
 * long id    = TestNumber.anyPositiveLong();
 * double price = TestNumber.anyDouble(0.01, 999.99);
 * }</pre>
 */
public class TestNumber {

    private TestNumber() {}

    /**
     * Generates a random {@code int} across the full {@code int} range.
     *
     * @return a random integer
     */
    public static int anyInt() {
        return RandomSource.INSTANCE.nextInt();
    }

    /**
     * Generates a random {@code int} in the range [0, {@code bound}).
     *
     * @param bound upper bound (exclusive); must be positive
     * @return a random integer in [0, {@code bound})
     */
    public static int anyInt(int bound) {
        return RandomSource.INSTANCE.nextInt(bound);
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
        if (min >= max) {
            throw new IllegalArgumentException("min must be less than max");
        }
        return RandomSource.INSTANCE.nextInt(max - min) + min;
    }

    /**
     * Generates a random positive {@code int} (i.e. &gt;= 1).
     *
     * @return a random integer in [1, {@link Integer#MAX_VALUE})
     */
    public static int anyPositiveInt() {
        return anyInt(1, Integer.MAX_VALUE);
    }

    /**
     * Generates a random positive {@code int} up to the given maximum.
     *
     * @param max upper bound (exclusive)
     * @return a random integer in [1, {@code max})
     */
    public static int anyPositiveInt(int max) {
        return anyInt(1, max);
    }

    /**
     * Generates a random {@code long} across the full {@code long} range.
     *
     * @return a random long
     */
    public static long anyLong() {
        return RandomSource.INSTANCE.nextLong();
    }

    /**
     * Generates a random {@code long} in the range [0, {@code bound}).
     *
     * @param bound upper bound (exclusive)
     * @return a random long in [0, {@code bound})
     */
    public static long anyLong(long bound) {
        return Math.abs(RandomSource.INSTANCE.nextLong()) % bound;
    }

    /**
     * Generates a random {@code long} in the range [{@code min}, {@code max}).
     *
     * @param min lower bound (inclusive)
     * @param max upper bound (exclusive)
     * @return a random long in [{@code min}, {@code max})
     * @throws IllegalArgumentException if {@code min >= max}
     */
    public static long anyLong(long min, long max) {
        if (min >= max) {
            throw new IllegalArgumentException("min must be less than max");
        }
        return min + (long) (RandomSource.INSTANCE.nextDouble() * (max - min));
    }

    /**
     * Generates a random non-negative {@code long}.
     *
     * @return a random long &gt;= 0
     */
    public static long anyPositiveLong() {
        return Math.abs(RandomSource.INSTANCE.nextLong());
    }

    /**
     * Generates a random {@code double} in the range [0.0, 1.0).
     *
     * @return a random double
     */
    public static double anyDouble() {
        return RandomSource.INSTANCE.nextDouble();
    }

    /**
     * Generates a random {@code double} in the range [{@code min}, {@code max}).
     *
     * @param min lower bound (inclusive)
     * @param max upper bound (exclusive)
     * @return a random double in [{@code min}, {@code max})
     */
    public static double anyDouble(double min, double max) {
        return min + (max - min) * RandomSource.INSTANCE.nextDouble();
    }

    /**
     * Generates a random {@code float} in the range [0.0, 1.0).
     *
     * @return a random float
     */
    public static float anyFloat() {
        return RandomSource.INSTANCE.nextFloat();
    }

    /**
     * Generates a random {@code float} in the range [{@code min}, {@code max}).
     *
     * @param min lower bound (inclusive)
     * @param max upper bound (exclusive)
     * @return a random float in [{@code min}, {@code max})
     */
    public static float anyFloat(float min, float max) {
        return min + (max - min) * RandomSource.INSTANCE.nextFloat();
    }
}
