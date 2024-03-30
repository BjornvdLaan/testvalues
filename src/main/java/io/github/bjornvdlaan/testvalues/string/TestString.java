package io.github.bjornvdlaan.testvalues.string;

import io.github.bjornvdlaan.testvalues.SingleTestValue;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;

import java.util.function.IntPredicate;
import java.util.stream.Collectors;

public class TestString extends SingleTestValue<String> {
    private Mode mode = Mode.ALL;
    private int size = 5;
    private TestString(TestValueConfiguration configuration) {
        this.configuration = configuration;
    }

    public static TestString with() {
        return TestString.with(TestValueConfiguration.defaultConfiguration());
    }

    public static TestString with(TestValueConfiguration configuration) {
        return new TestString(configuration);
    }

    @Override
    public String get() {
        return switch (this.mode) {
            case ALL -> get('!', '}', i -> true);
            case ALPHABETIC -> get('A', 'z', i -> (i <= 90 || i >= 97));
            case ALPHANUMERIC -> get('0', 'z', i -> (i <= 57 || i >= 65) && (i <= 90 || i >= 97));
        };
    }

    private String get(char origin, char bound, IntPredicate predicate) {
        return this.configuration.sourceOfRandomness()
                .ints(origin, bound + 1)
                .filter(predicate)
                .limit(this.size)
                .mapToObj(i -> (char) i)
                .map(String::valueOf)
                .collect(Collectors.joining());
    }

    public TestString size(int size) {
        this.size = size;
        return this;
    }

    public TestString allCharacters() {
        setMode(Mode.ALL);
        return this;
    }

    public TestString onlyAlphabetic() {
        setMode(Mode.ALPHABETIC);
        return this;
    }

    public TestString onlyAlphanumeric() {
        setMode(Mode.ALPHANUMERIC);
        return this;
    }

    private void setMode(Mode mode) {
        this.mode = mode;
    }

    private enum Mode {
        ALL, ALPHABETIC, ALPHANUMERIC
    }
}
