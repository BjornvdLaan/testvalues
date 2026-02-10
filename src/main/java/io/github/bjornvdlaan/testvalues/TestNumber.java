package io.github.bjornvdlaan.testvalues;

public class TestNumber {
    public static int anyInt() {
        return RandomSource.INSTANCE.nextInt();
    }

    public static int anyInt(int bound) {
        return RandomSource.INSTANCE.nextInt(bound);
    }

    public static int anyInt(int min, int max) {
        if (min >= max) {
            throw new IllegalArgumentException("min must be less than max");
        }
        return RandomSource.INSTANCE.nextInt(max - min) + min;
    }

    public static int anyPositiveInt() {
        return anyInt(1, Integer.MAX_VALUE);
    }

    public static int anyPositiveInt(int max) {
        return anyInt(1, max);
    }

    public static long anyLong() {
        return RandomSource.INSTANCE.nextLong();
    }

    public static long anyLong(long bound) {
        return Math.abs(RandomSource.INSTANCE.nextLong()) % bound;
    }

    public static long anyLong(long min, long max) {
        if (min >= max) {
            throw new IllegalArgumentException("min must be less than max");
        }
        return min + (long) (RandomSource.INSTANCE.nextDouble() * (max - min));
    }

    public static long anyPositiveLong() {
        return Math.abs(RandomSource.INSTANCE.nextLong());
    }

    public static double anyDouble() {
        return RandomSource.INSTANCE.nextDouble();
    }

    public static double anyDouble(double min, double max) {
        return min + (max - min) * RandomSource.INSTANCE.nextDouble();
    }

    public static float anyFloat() {
        return RandomSource.INSTANCE.nextFloat();
    }

    public static float anyFloat(float min, float max) {
        return min + (max - min) * RandomSource.INSTANCE.nextFloat();
    }
}
