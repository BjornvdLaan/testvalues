package io.github.bjornvdlaan.testvalues;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

class RandomSource {
    static final Random INSTANCE = ThreadLocalRandom.current();

    private RandomSource() {}

    static Random get() {
        return INSTANCE;
    }
}
