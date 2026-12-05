package pl.io.backend.registration.dto;

import pl.io.backend.registration.domain.RegistrationStatus;

import java.time.Instant;
import java.util.UUID;

public record RegistrationResponse(
        Long id,
        UUID userId,
        UUID eventId,
        RegistrationStatus status,
        Instant createdAt,
        Integer queuePosition
) {}
