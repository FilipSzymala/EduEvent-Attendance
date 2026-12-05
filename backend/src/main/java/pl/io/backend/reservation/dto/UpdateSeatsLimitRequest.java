package pl.io.backend.reservation.dto;

public record UpdateSeatsLimitRequest(
        int newLimit
) {
}
