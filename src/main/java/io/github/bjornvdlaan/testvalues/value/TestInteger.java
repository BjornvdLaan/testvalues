package io.github.bjornvdlaan.testvalues.value;

import io.github.bjornvdlaan.testvalues.SingleTestValue;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;

final class TestInteger implements SingleTestValue<Integer> {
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
            throw new IllegalArgumentException("Lower bound %d must be lower than upper bound %d"
                    .formatted(lowerBound, upperBound));
        }
    }
}
