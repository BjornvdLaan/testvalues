package io.github.bjornvdlaan.testvalues.value;

import io.github.bjornvdlaan.testvalues.TestValue;

public class TestValues {
    private TestValues() {
        throw new IllegalArgumentException();
    }

    public static TestValue<Boolean> bool() {
        return new TestBoolean();
    }

    public static TestValue<Boolean> bool(float changeOfTrue) {
        return new TestBoolean().chanceOfTrue(changeOfTrue);
    }

    public static TestValue<Character> character() {
        return new TestCharacter().allCharacters();
    }

    public static TestValue<Character> alphabeticCharacters() {
        return new TestCharacter().onlyAlphabetic();
    }

    public static TestValue<Integer> integer() {
        return new TestInteger();
    }

    public static TestValue<Integer> integerBetween(int lower, int upper) {
        return new TestInteger().between(lower, upper);
    }

    public static TestString string() {
        return new TestString();
    }
}
