package pl.io.backend.reservation.exception;

public class InvalidParticipantLimitException extends RegistrationException {
    public InvalidParticipantLimitException(int limit) {
        super("Participant limit cannot be negative: %d".formatted(limit));
    }
}
