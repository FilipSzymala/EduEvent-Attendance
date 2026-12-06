package pl.io.backend.calendar.integration;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Tymczasowa implementacja do czasu wdrożenia Modułu 4 (Zapisy uczestników).
 */
@Component
public class MockRegistrationCountProvider implements RegistrationCountProvider {

    @Override
    public int countRegistered(UUID eventId) {
        return 0;
    }
}