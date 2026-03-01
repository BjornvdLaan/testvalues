package io.github.bjornvdlaan.testvalues;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Generates random date and time values.
 *
 * <pre>{@code
 * LocalDate    date    = TestDateTime.anyLocalDate();
 * LocalDate    past    = TestDateTime.anyPastLocalDate();
 * LocalDate    future  = TestDateTime.anyFutureLocalDate();
 * LocalDateTime dt     = TestDateTime.anyLocalDateTime();
 * Instant      instant = TestDateTime.anyInstant();
 * }</pre>
 */
public class TestDateTime {

    private TestDateTime() {}

    /**
     * Generates a random {@link LocalDate} between 1970-01-01 and 2030-12-31 (inclusive).
     *
     * @return a random date in the range [1970-01-01, 2030-12-31]
     */
    public static LocalDate anyLocalDate() {
        return anyLocalDate(LocalDate.of(1970, 1, 1), LocalDate.of(2030, 12, 31));
    }

    /**
     * Generates a random {@link LocalDate} between the given bounds (inclusive).
     *
     * @param min the earliest possible date (inclusive)
     * @param max the latest possible date (inclusive)
     * @return a random date in [{@code min}, {@code max}]
     */
    public static LocalDate anyLocalDate(LocalDate min, LocalDate max) {
        long minDay = min.toEpochDay();
        long maxDay = max.toEpochDay();
        long randomDay = TestNumber.anyLong(minDay, maxDay);
        return LocalDate.ofEpochDay(randomDay);
    }

    /**
     * Generates a random {@link LocalDate} between 1970-01-01 and today (inclusive).
     *
     * @return a random date in the past or today
     */
    public static LocalDate anyPastLocalDate() {
        return anyLocalDate(LocalDate.of(1970, 1, 1), LocalDate.now());
    }

    /**
     * Generates a random {@link LocalDate} between today and 2030-12-31 (inclusive).
     *
     * @return a random date today or in the future
     */
    public static LocalDate anyFutureLocalDate() {
        return anyLocalDate(LocalDate.now(), LocalDate.of(2030, 12, 31));
    }

    /**
     * Generates a random {@link LocalDateTime} between the years 1970 and 2059.
     *
     * @return a random date-time value
     */
    public static LocalDateTime anyLocalDateTime() {
        return LocalDateTime.of(TestNumber.anyInt(1970, 2060), TestNumber.anyInt(1, 13),
                TestNumber.anyInt(1, 29), TestNumber.anyInt(0, 24), TestNumber.anyInt(0, 60));
    }

    /**
     * Generates a random {@link Instant} derived from {@link #anyLocalDateTime()},
     * converted using the system default time zone.
     *
     * @return a random instant
     */
    public static Instant anyInstant() {
        return anyLocalDateTime().atZone(ZoneId.systemDefault()).toInstant();
    }
}
