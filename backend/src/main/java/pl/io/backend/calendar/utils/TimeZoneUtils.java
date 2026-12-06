package pl.io.backend.calendar.utils;

import java.time.Instant;
import java.time.ZonedDateTime;

import static pl.io.backend.calendar.config.CalendarConfig.POLAND_ZONE;

public final class TimeZoneUtils {

    private TimeZoneUtils() {}

    public static ZonedDateTime convertToPolandTime(Instant instant) {
        return instant == null ? null : instant.atZone(POLAND_ZONE);
    }
}
