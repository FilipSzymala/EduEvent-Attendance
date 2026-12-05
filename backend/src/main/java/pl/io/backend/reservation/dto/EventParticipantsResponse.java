package pl.io.backend.reservation.dto;

import java.util.List;
import java.util.UUID;

public record EventParticipantsResponse(
        UUID eventId,
        List<RegistrationResponse> mainList,
        List<RegistrationResponse> waitingList
) {
}
