package io.github.bjornvdlaan.testvalues;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static io.github.bjornvdlaan.testvalues.TestNumber.anyInt;

/**
 * Generates random string values.
 *
 * <p>Use the static factory methods for common formats (email, phone, UUID), or
 * use the fluent {@link #stringWith()} builder for full control over length and
 * character set.
 *
 * <pre>{@code
 * String email = TestString.anyEmail();
 * String phone = TestString.anyPhoneNumber();
 * String name  = TestString.stringWith().minLength(3).maxLength(20).alphanumeric().get();
 * String code  = TestString.stringWith().exactLength(6).numeric().get();
 * }</pre>
 */
public class TestString {
    private static final Random random = ThreadLocalRandom.current();

    private TestString() {}

    /**
     * Returns a {@link StringConstraints} builder for constructing strings with
     * custom length and character-set constraints.
     *
     * @return a new {@link StringConstraints} builder with default settings
     */
    public static StringConstraints stringWith() {
        return new StringConstraints();
    }

    /**
     * Generates a random alphanumeric string of exactly the given length.
     *
     * @param length the exact number of characters
     * @return a non-null alphanumeric string of the specified length
     */
    public static String anyString(int length) {
        return stringWith().exactLength(length).alphanumeric().get();
    }

    /**
     * Generates a random email address in the form {@code xxxxxxxx@xxxxxxxxxx.tld}.
     *
     * @return a non-null email address string containing {@code @} and a domain
     */
    public static String anyEmail() {
        return anyString(8).toLowerCase() + "@" + anyDomain();
    }

    /**
     * Generates a random domain name in the form {@code xxxxxxxxxx.tld}.
     *
     * @return a non-null domain string
     */
    public static String anyDomain() {
        return anyString(10).toLowerCase() + "." + TestValues.anyOf("com", "org", "nl", "net", "io");
    }

    /**
     * Generates a random URL in the form {@code https://domain/path}.
     *
     * @return a non-null URL string starting with {@code https://}
     */
    public static String anyUrl() {
        return "https://" + anyDomain() + "/" + anyString(5).toLowerCase();
    }

    /**
     * Generates a random phone number in the form {@code +NNN-NNN-NNN-NNNN}.
     *
     * @return a non-null phone number string
     */
    public static String anyPhoneNumber() {
        return String.format("+%d-%03d-%03d-%04d",
                anyInt(1, 999),
                anyInt(100, 999),
                anyInt(100, 999),
                anyInt(1000, 9999));
    }

    /**
     * Generates a random IPv4 address string (e.g. {@code 192.168.1.1}).
     *
     * @return a non-null IP address string
     */
    public static String anyIpAddress() {
        return String.format("%d.%d.%d.%d",
                anyInt(1, 255), anyInt(0, 255), anyInt(0, 255), anyInt(1, 255));
    }

    /**
     * Generates a random UUID string (e.g. {@code 550e8400-e29b-41d4-a716-446655440000}).
     *
     * @return a non-null UUID string in standard hyphenated form
     */
    public static String anyUuid() {
        return UUID.randomUUID().toString();
    }

    /**
     * Character sets available for string generation.
     */
    public enum CharSet {
        /** A–Z and a–z */
        ALPHABETIC("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"),
        /** 0–9 */
        NUMERIC("0123456789"),
        /** A–Z, a–z, and 0–9 */
        ALPHANUMERIC("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"),
        /** a–z */
        LOWERCASE("abcdefghijklmnopqrstuvwxyz"),
        /** A–Z */
        UPPERCASE("ABCDEFGHIJKLMNOPQRSTUVWXYZ"),
        /** Common special characters */
        SPECIAL("!@#$%^&*()_+-=[]{}|;:,.<>?"),
        /** All of the above combined */
        ALL("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=[]{}|;:,.<>?");

        private final String chars;

        CharSet(String chars) {
            this.chars = chars;
        }

        /**
         * Returns the characters that make up this set.
         *
         * @return the character set as a string
         */
        public String getChars() {
            return chars;
        }
    }

    /**
     * Fluent builder for constructing random strings with specific constraints.
     *
     * <p>Defaults: length 1–100, alphanumeric character set, no prefix or suffix.
     *
     * <pre>{@code
     * // 8-character lowercase string prefixed with "user-"
     * String username = TestString.stringWith()
     *     .exactLength(8)
     *     .prefix("user-")
     *     .get();
     *
     * // 4–10 digit numeric string
     * String pin = TestString.stringWith()
     *     .minLength(4)
     *     .maxLength(10)
     *     .numeric()
     *     .get();
     * }</pre>
     */
    public static class StringConstraints {

        /** Creates a new {@code StringConstraints} with default settings (length 1–100, alphanumeric). */
        public StringConstraints() {}

        private int minLength = 1;
        private int maxLength = 100;
        private String prefix = "";
        private String suffix = "";
        private CharSet charSet = CharSet.ALPHANUMERIC;

        /**
         * Sets the minimum length of the generated string (inclusive).
         *
         * @param min minimum number of characters
         * @return this builder
         */
        public StringConstraints minLength(int min) {
            this.minLength = min;
            return this;
        }

        /**
         * Sets the maximum length of the generated string (inclusive).
         *
         * @param max maximum number of characters
         * @return this builder
         */
        public StringConstraints maxLength(int max) {
            this.maxLength = max;
            return this;
        }

        /**
         * Sets both minimum and maximum length to the same value.
         *
         * @param length the exact number of characters
         * @return this builder
         */
        public StringConstraints exactLength(int length) {
            this.minLength = length;
            this.maxLength = length;
            return this;
        }

        /**
         * Prepends a fixed string to every generated value.
         *
         * @param prefix the string to prepend
         * @return this builder
         */
        public StringConstraints prefix(String prefix) {
            this.prefix = prefix;
            return this;
        }

        /**
         * Appends a fixed string to every generated value.
         *
         * @param suffix the string to append
         * @return this builder
         */
        public StringConstraints suffix(String suffix) {
            this.suffix = suffix;
            return this;
        }

        /**
         * Uses the {@link CharSet#ALPHANUMERIC} character set (default).
         *
         * @return this builder
         */
        public StringConstraints alphanumeric() {
            this.charSet = CharSet.ALPHANUMERIC;
            return this;
        }

        /**
         * Uses the {@link CharSet#NUMERIC} character set (digits only).
         *
         * @return this builder
         */
        public StringConstraints numeric() {
            this.charSet = CharSet.NUMERIC;
            return this;
        }

        /**
         * Generates the random string according to the configured constraints.
         *
         * @return a non-null string matching the configured length, character set,
         *         prefix, and suffix
         */
        public String get() {
            int length = anyInt(minLength - prefix.length() - suffix.length(),
                    maxLength - prefix.length() - suffix.length() + 1);

            StringBuilder sb = new StringBuilder(length);
            String chars = charSet.getChars();
            for (int i = 0; i < length; i++) {
                sb.append(chars.charAt(RandomSource.INSTANCE.nextInt(chars.length())));
            }
            String middle = sb.toString();

            return prefix + middle + suffix;
        }
    }
}
