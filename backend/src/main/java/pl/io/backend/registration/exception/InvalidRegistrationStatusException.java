package pl.io.backend.registration.exception;

public class InvalidRegistrationStatusException extends RegistrationException {
    public InvalidRegistrationStatusException(String message) {
        super(message);
    }
}
