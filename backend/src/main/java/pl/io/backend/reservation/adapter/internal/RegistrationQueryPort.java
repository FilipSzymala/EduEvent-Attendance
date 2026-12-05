package pl.io.backend.reservation.adapter.internal;

import pl.io.backend.reservation.dto.EventOccupancyStats;
import pl.io.backend.reservation.dto.ParticipantRegistrationDto;

import java.util.List;
import java.util.UUID;

public interface RegistrationQueryPort {
    List<UUID> getMainListUserIds(UUID eventId);

    boolean isUserOnMainList(UUID eventId, UUID userId);

    List<ParticipantRegistrationDto> getUserActiveRegistrations(UUID userId);

    EventOccupancyStats getOccupancyStats(UUID eventId);
}
