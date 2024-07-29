package io.github.bjornvdlaan.testvalues.object;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TestStringTest {
    @Test
    void testBasicGeneration() {
        String value = TestString.create().get();

        assertThat(value).isNotNull();
        assertThat(value).isInstanceOf(String.class);
    }

    @Test
    void testStringsOfACertainSize() {
        String value = TestString.create().size(10).get();

        assertThat(value).isNotNull();
        assertThat(value).hasSize(10);
    }

    @Test
    void testAllStrings() {
        String value = TestString.create()
                .size(5)
                .allCharacters()
                .get();

        assertThat(value).isNotNull();
    }

    @Test
    void testAlphabeticStrings() {
        String value = TestString.create()
                .size(5)
                .onlyAlphabetic()
                .get();

        assertThat(value).isNotNull();
        assertThat(value).isAlphabetic();
    }

    @Test
    void testAlphanumericStrings() {
        String value = TestString.create()
                .size(5)
                .onlyAlphanumeric()
                .get();

        assertThat(value).isNotNull();
        assertThat(value).isAlphanumeric();
    }
}
