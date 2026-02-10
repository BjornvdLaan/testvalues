package io.github.bjornvdlaan.testvalues;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static io.github.bjornvdlaan.testvalues.TestNumber.anyInt;

public class TestString {
    private static final Random random = ThreadLocalRandom.current();

    public static StringConstraints stringWith() {
        return new StringConstraints();
    }

    public static String anyString(int length) {
        return stringWith().exactLength(length).alphanumeric().get();
    }

    public static String anyEmail() {
        return anyString(8).toLowerCase() + "@" + anyDomain();
    }

    public static String anyDomain() {
        return anyString(10).toLowerCase() + "." + TestValues.anyOf("com", "org", "nl", "net", "io");
    }

    public static String anyUrl() {
        return "https://" + anyDomain() + "/" + anyString(5).toLowerCase();
    }

    public static String anyPhoneNumber() {
        return String.format("+%d-%03d-%03d-%04d",
                anyInt(1, 999),
                anyInt(100, 999),
                anyInt(100, 999),
                anyInt(1000, 9999));
    }

    public static String anyIpAddress() {
        return String.format("%d.%d.%d.%d",
                anyInt(1, 255), anyInt(0, 255), anyInt(0, 255), anyInt(1, 255));
    }

    public static String anyUuid() {
        return UUID.randomUUID().toString();
    }

    public enum CharSet {
        ALPHABETIC("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"),
        NUMERIC("0123456789"),
        ALPHANUMERIC("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"),
        LOWERCASE("abcdefghijklmnopqrstuvwxyz"),
        UPPERCASE("ABCDEFGHIJKLMNOPQRSTUVWXYZ"),
        SPECIAL("!@#$%^&*()_+-=[]{}|;:,.<>?"),
        ALL("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=[]{}|;:,.<>?");

        private final String chars;

        CharSet(String chars) {
            this.chars = chars;
        }

        public String getChars() {
            return chars;
        }
    }

    public static class StringConstraints {
        private int minLength = 1;
        private int maxLength = 100;
        private String prefix = "";
        private String suffix = "";
        private CharSet charSet = CharSet.ALPHANUMERIC;

        public StringConstraints minLength(int min) {
            this.minLength = min;
            return this;
        }

        public StringConstraints maxLength(int max) {
            this.maxLength = max;
            return this;
        }

        public StringConstraints exactLength(int length) {
            this.minLength = length;
            this.maxLength = length;
            return this;
        }

        public StringConstraints prefix(String prefix) {
            this.prefix = prefix;
            return this;
        }

        public StringConstraints suffix(String suffix) {
            this.suffix = suffix;
            return this;
        }

        public StringConstraints alphanumeric() {
            this.charSet = CharSet.ALPHANUMERIC;
            return this;
        }

        public StringConstraints numeric() {
            this.charSet = CharSet.NUMERIC;
            return this;
        }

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
