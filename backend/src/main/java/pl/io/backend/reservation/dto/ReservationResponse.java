package pl.io.backend.reservation.dto;

import pl.io.backend.reservation.domain.ReservationStatus;

import java.time.Instant;
import java.util.UUID;

public record ReservationResponse(
        long id,
        UUID userId,
        UUID eventId,
        ReservationStatus status,
        Instant createdAt,
        Integer queuePosition
) {}
