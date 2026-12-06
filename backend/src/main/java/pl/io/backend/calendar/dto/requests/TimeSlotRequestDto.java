package pl.io.backend.calendar.dto.requests;

import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;
import java.util.UUID;

public record TimeSlotRequestDto(
        @NotNull(message = "Identyfikator miejsca jest wymagany")
        UUID placeId,
        @NotNull(message = "Data rozpoczęcia jest wymagana")
        ZonedDateTime startDate,
        @NotNull(message = "Data zakończenia jest wymagana")
        ZonedDateTime endDate,
        UUID excludeEventId
) {
}