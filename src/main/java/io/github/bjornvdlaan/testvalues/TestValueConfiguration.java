package io.github.bjornvdlaan.testvalues;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.random.RandomGenerator;

public class TestValueConfiguration {
    private RandomGenerator sourceOfRandomness = new Random();
    private Map<String, String> additionalConfiguration = new HashMap<>();

    public static TestValueConfiguration defaultConfiguration() {
        return new TestValueConfiguration();
    }

    public TestValueConfiguration withSourceOfRandomness(RandomGenerator sourceOfRandomness) {
        this.sourceOfRandomness = sourceOfRandomness;
        return this;
    }

    public RandomGenerator sourceOfRandomness() {
        return this.sourceOfRandomness;
    }

    public Map<String, String> additionalConfiguration() {
        return this.additionalConfiguration;
    }
}
