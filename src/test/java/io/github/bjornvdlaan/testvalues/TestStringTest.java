package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TestStringTest {

    @Test
    void anyString_shouldGenerateStringOfGivenLength() {
        String result = TestString.anyString(20);

        assertThat(result).hasSize(20);
    }

    @Test
    void stringWith_exactLength_shouldMatch() {
        String result = TestString.stringWith().exactLength(15).get();

        assertThat(result).hasSize(15);
    }

    @Test
    void stringWith_minMaxLength_shouldBeInRange() {
        for (int i = 0; i < 100; i++) {
            String result = TestString.stringWith().minLength(5).maxLength(10).get();

            assertThat(result.length()).isBetween(5, 10);
        }
    }

    @Test
    void stringWith_alphanumeric_shouldContainOnlyAlphanumeric() {
        String result = TestString.stringWith().exactLength(50).alphanumeric().get();

        assertThat(result).matches("[A-Za-z0-9]+");
    }

    @Test
    void stringWith_numeric_shouldContainOnlyDigits() {
        String result = TestString.stringWith().exactLength(50).numeric().get();

        assertThat(result).matches("[0-9]+");
    }

    @Test
    void stringWith_prefix_shouldStartWithPrefix() {
        String result = TestString.stringWith().prefix("PREFIX_").exactLength(20).get();

        assertThat(result).startsWith("PREFIX_");
        assertThat(result).hasSize(20);
    }

    @Test
    void stringWith_suffix_shouldEndWithSuffix() {
        String result = TestString.stringWith().suffix("_SUFFIX").exactLength(20).get();

        assertThat(result).endsWith("_SUFFIX");
        assertThat(result).hasSize(20);
    }

    @Test
    void anyEmail_shouldMatchEmailPattern() {
        String result = TestString.anyEmail();

        assertThat(result).matches("[a-z0-9]+@[a-z0-9]+\\.[a-z]{2,6}");
    }

    @Test
    void anyDomain_shouldMatchDomainPattern() {
        String result = TestString.anyDomain();

        assertThat(result).matches("[a-z0-9]+\\.(com|org|nl|net|io)");
    }

    @Test
    void anyUrl_shouldStartWithHttps() {
        String result = TestString.anyUrl();

        assertThat(result).startsWith("https://");
        assertThat(result).contains(".");
    }

    @Test
    void anyPhoneNumber_shouldMatchPhonePattern() {
        String result = TestString.anyPhoneNumber();

        assertThat(result).matches("\\+\\d{1,3}-\\d{3}-\\d{3}-\\d{4}");
    }

    @Test
    void anyIpAddress_shouldMatchIpPattern() {
        String result = TestString.anyIpAddress();

        assertThat(result).matches("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}");
    }

    @Test
    void anyUuid_shouldBeValidUuid() {
        String result = TestString.anyUuid();

        assertThat(UUID.fromString(result)).isNotNull();
    }
}
