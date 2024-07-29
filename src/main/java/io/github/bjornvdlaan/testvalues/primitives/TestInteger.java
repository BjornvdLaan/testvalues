package io.github.bjornvdlaan.testvalues.primitives;

import io.github.bjornvdlaan.testvalues.PrimitiveTestValue;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;

final class TestInteger implements PrimitiveTestValue<Integer> {
    private int lowerBound = Integer.MIN_VALUE;
    private int upperBound = Integer.MAX_VALUE;

    TestInteger() {
    }

    @Override
    public Integer get() {
        return TestValueConfiguration.getConfiguration().sourceOfRandomness().nextInt(lowerBound, upperBound);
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
}
