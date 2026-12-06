package pl.io.backend.calendar.mappers;

import pl.io.backend.calendar.dto.CalendarTileDto;
import pl.io.backend.calendar.dto.EventPreviewDto;
import pl.io.backend.calendar.utils.TimeZoneUtils;
import pl.io.backend.event.integration.provided.EventInfo;

public final class EventMappers {

    private EventMappers () {}

    public static CalendarTileDto toCalendarTile(EventInfo eventInfo, int availableSeats) {
        return new CalendarTileDto(
                eventInfo.id(),
                eventInfo.name(),
                TimeZoneUtils.convertToPolandTime(eventInfo.startDate()),
                TimeZoneUtils.convertToPolandTime(eventInfo.endDate()),
                eventInfo.placeName(),
                eventInfo.status(),
                availableSeats
        );
    }

    public static EventPreviewDto toEventPreviewDto(EventInfo eventInfo, int availableSeats) {
        return new EventPreviewDto(
                eventInfo.id(),
                eventInfo.name(),
                eventInfo.description(),
                TimeZoneUtils.convertToPolandTime(eventInfo.startDate()),
                TimeZoneUtils.convertToPolandTime(eventInfo.endDate()),
                eventInfo.placeName(),
                eventInfo.placeAddress(),
                eventInfo.status(),
                eventInfo.limit(),
                availableSeats,
                "/api/events/" + eventInfo.id()
        );
    }
}
