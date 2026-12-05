package pl.io.backend.calendar.exceptions;

public class CalendarAccessDeniedException extends RuntimeException {

    public CalendarAccessDeniedException(String message) {
        super(message);
    }
}