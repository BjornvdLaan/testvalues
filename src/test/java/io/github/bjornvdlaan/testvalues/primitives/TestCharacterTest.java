package io.github.bjornvdlaan.testvalues.primitives;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TestCharacterTest {
    @Test
    void testBasicGeneration() {
        Character value = new TestCharacter().get();

        assertThat(value).isNotNull();
        assertThat(value).isInstanceOf(Character.class);
    }

    @Test
    void testWithAllCharacters() {
        Character value = new TestCharacter().allCharacters().get();

        assertThat(value).isNotNull();
        assertThat(value).isInstanceOf(Character.class);
    }

    @Test
    void testOnlyAlphabeticCharacters() {
        Character value = new TestCharacter().onlyAlphabetic().get();

        assertThat(value).isNotNull();
        assertThat(value).isGreaterThanOrEqualTo('a');
        assertThat(value).isLessThanOrEqualTo('z');
        assertThat(value).isInstanceOf(Character.class);
    }
}
