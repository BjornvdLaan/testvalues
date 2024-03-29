package io.github.bjornvdlaan.testvalues.boxed;

import io.github.bjornvdlaan.testvalues.TestSingleValueGenerator;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;

public class IntValueGenerator extends TestSingleValueGenerator<Integer> {
    private int lowerBound = Integer.MIN_VALUE;
    private int upperBound = Integer.MAX_VALUE;

    private IntValueGenerator(TestValueConfiguration configuration) {
        this.configuration = configuration;
    }

    public static IntValueGenerator with() {
        return new IntValueGenerator(TestValueConfiguration.getDefaultConfiguration());
    }

    public static IntValueGenerator withDefault() {
        return IntValueGenerator.with();
    }

    @Override
    public Integer get() {
        return configuration.sourceOfRandomness().nextInt(lowerBound, upperBound);
    }

    public IntValueGenerator lowerBound(int lowerBound) {
        this.lowerBound = lowerBound;
        return this;
    }

    public IntValueGenerator upperBound(int upperBound) {
        this.upperBound = upperBound;
        return this;
    }

    public IntValueGenerator between(int lowerBound, int upperBound) {
        if (lowerBound <= upperBound) {
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
            return this;
        } else {
            throw new IllegalArgumentException();
        }
    }
}
