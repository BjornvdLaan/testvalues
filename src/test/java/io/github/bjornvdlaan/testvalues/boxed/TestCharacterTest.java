package io.github.bjornvdlaan.testvalues.boxed;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TestCharacterTest {
    @Test
    void testBasicGeneration() {
        Character value = TestCharacter.with().get();

        assertThat(value).isNotNull();
        assertThat(value).isInstanceOf(Character.class);
    }

    @Test
    void testBasicGenerationShortcut() {
        Character value = TestCharacter.getValue();

        assertThat(value).isNotNull();
        assertThat(value).isInstanceOf(Character.class);
    }

    @Test
    void testWithAllCharacters() {
        Character value = TestCharacter.with().allCharacters().get();

        assertThat(value).isNotNull();
        assertThat(value).isInstanceOf(Character.class);
    }

    @Test
    void testOnlyAlphabeticCharacters() {
        Character value = TestCharacter.with().onlyAlphabetic().get();

        assertThat(value).isNotNull();
        assertThat(value).isGreaterThanOrEqualTo('a');
        assertThat(value).isLessThanOrEqualTo('z');
        assertThat(value).isInstanceOf(Character.class);
    }
}
