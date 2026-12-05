package pl.io.backend.calendar.dto;

import pl.io.backend.event.domain.enums.EventStatus;

import java.time.ZonedDateTime;
import java.util.UUID;

public record EventPreviewDto(
        UUID eventId,
        String name,
        String description,
        ZonedDateTime startDate,
        ZonedDateTime endDate,
        String placeName,
        String placeAddress,
        EventStatus status,
        int limit,
        int availableSeats,
        String detailsUrl
) {
}