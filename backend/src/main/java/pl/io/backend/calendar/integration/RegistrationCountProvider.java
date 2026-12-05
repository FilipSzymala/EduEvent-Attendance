package pl.io.backend.calendar.integration;

import java.util.UUID;

public interface RegistrationCountProvider {

    int countRegistered(UUID eventId);
}