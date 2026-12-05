package pl.io.backend.reservation.exception;

import java.util.UUID;

public class EventNotAvailableException extends RegistrationException {
    public EventNotAvailableException(UUID eventId) {
        super("Event not found with ID: " + eventId);
    }
}
