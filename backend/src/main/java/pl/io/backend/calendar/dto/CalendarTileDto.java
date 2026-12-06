package pl.io.backend.calendar.dto;

import pl.io.backend.event.domain.enums.EventStatus;

import java.time.ZonedDateTime;
import java.util.UUID;

public record CalendarTileDto(
        UUID eventId,
        String name,
        ZonedDateTime startDate,
        ZonedDateTime endDate,
        String placeName,
        EventStatus status,
        int availableSeats
) {
}