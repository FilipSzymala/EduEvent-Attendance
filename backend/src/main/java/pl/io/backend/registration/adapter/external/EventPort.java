package pl.io.backend.registration.adapter.external;

import java.util.UUID;

public interface EventPort {
    int getParticipantLimit(UUID eventId);
    boolean isRegistrationOpen(UUID eventId);
}
