package io.github.bjornvdlaan.testvalues.boxed;

import io.github.bjornvdlaan.testvalues.SingleTestValue;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;

public class TestInteger extends SingleTestValue<Integer> {
    private int lowerBound = Integer.MIN_VALUE;
    private int upperBound = Integer.MAX_VALUE;

    private TestInteger(TestValueConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public Integer get() {
        return configuration.sourceOfRandomness().nextInt(lowerBound, upperBound);
    }

    public TestInteger lowerBound(int lowerBound) {
        this.lowerBound = lowerBound;
        return this;
    }

    public TestInteger upperBound(int upperBound) {
        this.upperBound = upperBound;
        return this;
    }

    public TestInteger between(int lowerBound, int upperBound) {
        if (lowerBound <= upperBound) {
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
            return this;
        } else {
            throw new IllegalArgumentException();
        }
    }

    public static TestInteger with() {
        return TestInteger.with(TestValueConfiguration.defaultConfiguration());
    }

    public static TestInteger with(TestValueConfiguration configuration) {
        return new TestInteger(configuration);
    }

    public static Integer getValue() {
        return TestInteger.with().get();
    }
}
