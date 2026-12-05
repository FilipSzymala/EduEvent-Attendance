package pl.io.backend.event.service.exception;

public class EventStateException extends RuntimeException {
    public EventStateException(String message) {
        super(message);
    }
}
