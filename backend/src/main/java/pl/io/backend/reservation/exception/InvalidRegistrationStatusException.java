package pl.io.backend.reservation.exception;

public class InvalidRegistrationStatusException extends RegistrationException {
    public InvalidRegistrationStatusException(String message) {
        super(message);
    }
}
