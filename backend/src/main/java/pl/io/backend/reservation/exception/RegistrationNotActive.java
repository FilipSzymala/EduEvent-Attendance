package pl.io.backend.reservation.exception;

public class RegistrationNotActive extends RegistrationNotFoundException {
    public RegistrationNotActive(String message) {
        super(message);
    }
}
