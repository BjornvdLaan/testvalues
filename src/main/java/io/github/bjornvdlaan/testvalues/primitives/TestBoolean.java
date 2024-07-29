package io.github.bjornvdlaan.testvalues.primitives;

import io.github.bjornvdlaan.testvalues.PrimitiveTestValue;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;

public class TestBoolean implements PrimitiveTestValue<Boolean> {
    private float chanceOfTrue = 0.5f;

    TestBoolean() {
    }

    @Override
    public Boolean get() {
        return TestValueConfiguration.getConfiguration().sourceOfRandomness().nextFloat(0.0f, 1.0f) <= chanceOfTrue;
    }

    TestBoolean chanceOfTrue(float chanceOfTrue) {
        if (chanceOfTrue >= 0.0f && chanceOfTrue <= 1.0) {
            this.chanceOfTrue = chanceOfTrue;
            return this;
        } else {
            throw new IllegalArgumentException();
        }
    }

    TestBoolean chanceOfFalse(float chanceOfFalse) {
        return chanceOfTrue(1.0f - chanceOfFalse);
    }
}
