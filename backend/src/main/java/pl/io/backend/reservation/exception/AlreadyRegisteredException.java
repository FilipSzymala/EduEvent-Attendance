package pl.io.backend.reservation.exception;

import java.util.UUID;

public class AlreadyRegisteredException extends RuntimeException {
    public AlreadyRegisteredException(UUID userId, UUID eventId) {
        super("User " + userId + " is already registered for event " + eventId);
    }
}
