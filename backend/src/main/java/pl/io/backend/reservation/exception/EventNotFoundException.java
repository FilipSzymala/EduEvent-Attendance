package pl.io.backend.reservation.exception;

import java.util.UUID;

public class EventNotFoundException extends RegistrationException {
    public EventNotFoundException(UUID eventId) {
        super("Event not found with ID: " + eventId);
    }
}
