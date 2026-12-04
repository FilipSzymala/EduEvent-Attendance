package pl.io.backend.reservation.dto;

import pl.io.backend.reservation.domain.RegistrationStatus;

import java.time.Instant;
import java.util.UUID;

public record ParticipantRegistrationDto(
        UUID userId,
        UUID eventId,
        RegistrationStatus status,
        Instant createdAt
) {
}
