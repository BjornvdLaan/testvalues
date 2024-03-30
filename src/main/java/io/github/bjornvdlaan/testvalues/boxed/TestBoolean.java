package io.github.bjornvdlaan.testvalues.boxed;

import io.github.bjornvdlaan.testvalues.SingleTestValue;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;

public class TestBoolean extends SingleTestValue<Boolean> {
    private float chanceOfTrue = 0.5f;

    private TestBoolean(TestValueConfiguration configuration) {
        this.configuration = configuration;
    }

    public static TestBoolean with() {
        return TestBoolean.with(TestValueConfiguration.defaultConfiguration());
    }

    public static TestBoolean with(TestValueConfiguration configuration) {
        return new TestBoolean(configuration);
    }

    public static Boolean getValue() {
        return TestBoolean.with().get();
    }

    @Override
    public Boolean get() {
        return configuration.sourceOfRandomness().nextFloat(0.0f, 1.0f) <= chanceOfTrue;
    }

    public TestBoolean chanceOfTrue(float chanceOfTrue) {
        if (chanceOfTrue >= 0.0f && chanceOfTrue <= 1.0) {
            this.chanceOfTrue = chanceOfTrue;
            return this;
        } else {
            throw new IllegalArgumentException();
        }
    }

    public TestBoolean chanceOfFalse(float chanceOfFalse) {
        return chanceOfTrue(1.0f - chanceOfFalse);
    }
}
