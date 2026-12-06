package pl.io.backend.registration.dto;

import java.util.UUID;

public record SeatsLimitUpdateResponse(
        UUID eventId,
        int newLimit,
        int promotedCount
) {
}
