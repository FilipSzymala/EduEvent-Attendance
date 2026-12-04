package pl.io.backend.reservation.adapter.out;

import java.util.UUID;

public interface EventPort {
    int getParticipantLimit(UUID eventId);
    boolean isRegistrationOpen(UUID eventId);
}
