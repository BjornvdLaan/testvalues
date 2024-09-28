package io.github.bjornvdlaan.testvalues.value;

import io.github.bjornvdlaan.testvalues.SingleTestValue;
import io.github.bjornvdlaan.testvalues.TestValueConfiguration;

import java.nio.charset.StandardCharsets;

public class TestCharacter implements SingleTestValue<Character> {
    private CharacterMode mode = CharacterMode.ALL;

    TestCharacter() {
    }

    @Override
    public Character get() {
        return switch (this.mode) {
            case ALL -> {
                byte[] b = new byte[1];
                TestValueConfiguration.getConfiguration().sourceOfRandomness().nextBytes(b);
                yield new String(b, StandardCharsets.UTF_8).toCharArray()[0];
            }
            case ALPHABETIC ->
                    (char) TestValueConfiguration.getConfiguration().sourceOfRandomness().nextInt('a', 'z' + 1);
        };
    }

    TestCharacter allCharacters() {
        this.mode = CharacterMode.ALL;
        return this;
    }

    TestCharacter onlyAlphabetic() {
        this.mode = CharacterMode.ALPHABETIC;
        return this;
    }

    enum CharacterMode {
        ALL, ALPHABETIC
    }
}
