package io.github.bjornvdlaan.testvalues;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TestDateTimeTest {

    @Test
    void anyLocalDate_shouldReturnDateInDefaultRange() {
        for (int i = 0; i < 100; i++) {
            LocalDate result = TestDateTime.anyLocalDate();

            assertThat(result).isAfterOrEqualTo(LocalDate.of(1970, 1, 1));
            assertThat(result).isBeforeOrEqualTo(LocalDate.of(2030, 12, 31));
        }
    }

    @Test
    void anyLocalDate_withRange_shouldBeInRange() {
        LocalDate min = LocalDate.of(2020, 1, 1);
        LocalDate max = LocalDate.of(2020, 12, 31);

        for (int i = 0; i < 100; i++) {
            LocalDate result = TestDateTime.anyLocalDate(min, max);

            assertThat(result).isAfterOrEqualTo(min);
            assertThat(result).isBeforeOrEqualTo(max);
        }
    }

    @Test
    void anyPastLocalDate_shouldBeBeforeToday() {
        for (int i = 0; i < 100; i++) {
            LocalDate result = TestDateTime.anyPastLocalDate();

            assertThat(result).isBeforeOrEqualTo(LocalDate.now());
        }
    }

    @Test
    void anyFutureLocalDate_shouldBeAfterToday() {
        for (int i = 0; i < 100; i++) {
            LocalDate result = TestDateTime.anyFutureLocalDate();

            assertThat(result).isAfterOrEqualTo(LocalDate.now());
        }
    }

    @Test
    void anyLocalDateTime_shouldReturnValidDateTime() {
        for (int i = 0; i < 100; i++) {
            LocalDateTime result = TestDateTime.anyLocalDateTime();

            assertThat(result).isNotNull();
            assertThat(result.getYear()).isBetween(1970, 2059);
            assertThat(result.getMonthValue()).isBetween(1, 12);
            assertThat(result.getDayOfMonth()).isBetween(1, 28);
            assertThat(result.getHour()).isBetween(0, 23);
            assertThat(result.getMinute()).isBetween(0, 59);
        }
    }

    @Test
    void anyInstant_shouldReturnNonNull() {
        Instant result = TestDateTime.anyInstant();

        assertThat(result).isNotNull();
    }
}
