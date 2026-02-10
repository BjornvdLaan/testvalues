package io.github.bjornvdlaan.testvalues;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class TestDateTime {
    public static LocalDate anyLocalDate() {
        return anyLocalDate(LocalDate.of(1970, 1, 1), LocalDate.of(2030, 12, 31));
    }

    public static LocalDate anyLocalDate(LocalDate min, LocalDate max) {
        long minDay = min.toEpochDay();
        long maxDay = max.toEpochDay();
        long randomDay = TestNumber.anyLong(minDay, maxDay);
        return LocalDate.ofEpochDay(randomDay);
    }

    public static LocalDate anyPastLocalDate() {
        return anyLocalDate(LocalDate.of(1970, 1, 1), LocalDate.now());
    }

    public static LocalDate anyFutureLocalDate() {
        return anyLocalDate(LocalDate.now(), LocalDate.of(2030, 12, 31));
    }

    public static LocalDateTime anyLocalDateTime() {
        return LocalDateTime.of(TestNumber.anyInt(1970, 2060), TestNumber.anyInt(1, 13),
                TestNumber.anyInt(1, 29), TestNumber.anyInt(0, 24), TestNumber.anyInt(0, 60));
    }

    public static Instant anyInstant() {
        return anyLocalDateTime().atZone(ZoneId.systemDefault()).toInstant();
    }
}
