package pl.io.backend.registration.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.io.backend.registration.dto.EventParticipantsResponse;
import pl.io.backend.registration.dto.SeatsLimitUpdateResponse;
import pl.io.backend.registration.dto.UpdateSeatsLimitRequest;
import pl.io.backend.registration.service.RegistrationManager;

import java.util.UUID;

@RestController
@RequestMapping("/api/events/{eventId}")
public class OrganizerRegistrationController {
    private final RegistrationManager registrationManager;

    public OrganizerRegistrationController(RegistrationManager registrationManager) {
        this.registrationManager = registrationManager;
    }

    @DeleteMapping("/registrations")
    public ResponseEntity<Void> cancelRegistration(
            @PathVariable UUID eventId,
            @RequestHeader("X-User-Id") UUID userId
    ) {
        registrationManager.cancelRegistration(userId, eventId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/participants")
    public ResponseEntity<EventParticipantsResponse> getEventParticipants(@PathVariable UUID eventId) {
        var mainList = registrationManager.getMainList(eventId);
        var waitingList = registrationManager.getWaitingList(eventId);
        return ResponseEntity.ok(new EventParticipantsResponse(eventId, mainList, waitingList));
    }

    @PutMapping("/seats-limit")
    public ResponseEntity<SeatsLimitUpdateResponse> updateSeatsLimit(
            @PathVariable UUID eventId,
            @RequestBody UpdateSeatsLimitRequest request
    ) {
        int promotedCount = registrationManager.onParticipantLimitIncreased(eventId, request.newLimit());
        return ResponseEntity.ok(new SeatsLimitUpdateResponse(eventId, request.newLimit(), promotedCount));
    }
}
