package io.github.bjornvdlaan.testvalues.boxed;

import io.github.bjornvdlaan.testvalues.TestValueConfiguration;
import io.github.bjornvdlaan.testvalues.TestSingleValueGenerator;

public class BooleanValueGenerator extends TestSingleValueGenerator<Boolean> {
    private float chanceOfTrue = 0.5f;

    private BooleanValueGenerator(TestValueConfiguration configuration) {
        this.configuration = configuration;
    }

    public static BooleanValueGenerator with() {
        return new BooleanValueGenerator(TestValueConfiguration.getDefaultConfiguration());
    }

    public static BooleanValueGenerator withDefault() {
        return BooleanValueGenerator.with();
    }

    @Override
    public Boolean get() {
        return configuration.sourceOfRandomness().nextFloat(0.0f, 1.0f) <= chanceOfTrue;
    }

    public BooleanValueGenerator chanceOfTrue(float chanceOfTrue) {
        if (chanceOfTrue >= 0.0f && chanceOfTrue <= 1.0) {
            this.chanceOfTrue = chanceOfTrue;
            return this;
        } else {
            throw new IllegalArgumentException();
        }
    }

    public BooleanValueGenerator chanceOfFalse(float chanceOfFalse) {
        return chanceOfTrue(1.0f - chanceOfFalse);
    }
}
