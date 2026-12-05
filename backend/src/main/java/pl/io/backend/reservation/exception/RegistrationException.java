package pl.io.backend.reservation.exception;

public abstract class RegistrationException extends RuntimeException {
    public RegistrationException(String message) {
        super(message);
    }
}
