package pl.io.backend.calendar.exceptions;

import java.util.UUID;

public class CalendarEventNotFoundException extends RuntimeException {

    public CalendarEventNotFoundException(UUID eventId) {
        super("Nie znaleziono wydarzenia o identyfikatorze: " + eventId);
    }
}