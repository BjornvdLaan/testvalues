package nl.bjornvanderlaan.testvalues;

import java.util.Random;
import java.util.random.RandomGenerator;

public record TestValueConfiguration(RandomGenerator sourceOfRandomness) {
    public static TestValueConfiguration getDefaultConfiguration() {
        return new TestValueConfiguration(new Random());
    }
}
