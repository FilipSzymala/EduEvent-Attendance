package pl.io.backend.reservation.dto;

import java.util.UUID;

public record SeatsLimitUpdateResponse(
        UUID eventId,
        int newLimit,
        int promotedCount
) {
}
