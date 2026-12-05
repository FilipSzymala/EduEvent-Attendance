package pl.io.backend.registration.dto;

import java.util.List;
import java.util.UUID;

public record EventParticipantsResponse(
        UUID eventId,
        List<RegistrationResponse> mainList,
        List<RegistrationResponse> waitingList
) {
}
