package pl.io.backend.calendar.utils;

import org.junit.jupiter.api.Test;
import pl.io.backend.calendar.config.CalendarConfig;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TimeZoneUtilsTest {

    @Test
    void convertToPolandTimeReturnsNullForNullInput() {
        assertThat(TimeZoneUtils.convertToPolandTime(null)).isNull();
    }

    @Test
    void convertToPolandTimeHandlesSummerTimeCest() {
        Instant utc = Instant.parse("2026-07-15T10:30:00Z");

        ZonedDateTime result = TimeZoneUtils.convertToPolandTime(utc);

        assertThat(result.getZone()).isEqualTo(CalendarConfig.POLAND_ZONE);
        assertThat(result.getOffset()).isEqualTo(ZoneOffset.ofHours(2));
        assertThat(result.getHour()).isEqualTo(12);
        assertThat(result.getMinute()).isEqualTo(30);
    }

    @Test
    void convertToPolandTimeHandlesWinterTimeCet() {
        Instant utc = Instant.parse("2026-01-15T10:30:00Z");

        ZonedDateTime result = TimeZoneUtils.convertToPolandTime(utc);

        assertThat(result.getZone()).isEqualTo(CalendarConfig.POLAND_ZONE);
        assertThat(result.getOffset()).isEqualTo(ZoneOffset.ofHours(1));
        assertThat(result.getHour()).isEqualTo(11);
        assertThat(result.getMinute()).isEqualTo(30);
    }
}