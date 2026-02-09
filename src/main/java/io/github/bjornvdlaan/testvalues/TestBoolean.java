package io.github.bjornvdlaan.testvalues;

class TestBoolean {
    public static boolean anyBoolean() {
        return RandomSource.INSTANCE.nextBoolean();
    }

    public static boolean anyBoolean(double probabilityOfTrue) {
        return RandomSource.INSTANCE.nextDouble() < probabilityOfTrue;
    }
}
