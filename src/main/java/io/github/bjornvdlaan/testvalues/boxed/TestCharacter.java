package io.github.bjornvdlaan.testvalues.boxed;

import io.github.bjornvdlaan.testvalues.SingleTestValue;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class TestCharacter extends SingleTestValue<Character> {

    private CharacterMode mode = CharacterMode.ALL;

    enum CharacterMode {
        ALL, ALPHABETIC
    }

    private TestCharacter(TestValueConfiguration configuration) {
        this.configuration = configuration;
    }
    
    @Override
    public Character get() {
        return switch (this.mode) {
            case ALL -> {
                byte[] b = new byte[1];
                configuration.sourceOfRandomness().nextBytes(b);
                yield new String(b, StandardCharsets.UTF_8).toCharArray()[0];
            }
            case ALPHABETIC ->
                    (char) this.configuration.sourceOfRandomness().nextInt('a', 'z' + 1);
        };
    }

    public TestCharacter allCharacters() {
        this.mode = CharacterMode.ALL;
        return this;
    }

    public TestCharacter onlyAlphabetic() {
        this.mode = CharacterMode.ALPHABETIC;
        return this;
    }

    public static TestCharacter with() {
        return TestCharacter.with(TestValueConfiguration.defaultConfiguration());
    }

    public static TestCharacter with(TestValueConfiguration configuration) {
        return new TestCharacter(configuration);
    }

    public static Character getValue() {
        return TestCharacter.with().get();
    }
}
