package pl.io.backend.calendar.integration;

import pl.io.backend.event.integration.provided.EventInfo;

import java.util.UUID;

public interface RegistrationCountProvider {

    int countRegistered(UUID eventId);

    default int calculateAvailableSeats(EventInfo event) {
        return Math.max(0, event.limit() - countRegistered(event.id()));
    }
}