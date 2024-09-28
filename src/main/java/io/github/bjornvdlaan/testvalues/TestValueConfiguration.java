package io.github.bjornvdlaan.testvalues;

import java.util.Random;
import java.util.random.RandomGenerator;

public class TestValueConfiguration {
    private static final TestValueConfiguration CONFIGURATION = new TestValueConfiguration();
    private RandomGenerator sourceOfRandomness = new Random();

    private TestValueConfiguration() {
    }

    public static TestValueConfiguration getConfiguration() {
        return CONFIGURATION;
    }

    public TestValueConfiguration withSourceOfRandomness(RandomGenerator sourceOfRandomness) {
        setSourceOfRandomness(sourceOfRandomness);
        return this;
    }

    public void setSourceOfRandomness(RandomGenerator sourceOfRandomness) {
        this.sourceOfRandomness = sourceOfRandomness;
    }

    public RandomGenerator sourceOfRandomness() {
        return this.sourceOfRandomness;
    }
}
