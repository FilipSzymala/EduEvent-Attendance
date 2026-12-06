package pl.io.backend.registration.exception;

import java.util.UUID;

public class AlreadyRegisteredException extends RegistrationException {
    public AlreadyRegisteredException(UUID userId, UUID eventId) {
        super("User " + userId + " is already registered for event " + eventId);
    }
}
