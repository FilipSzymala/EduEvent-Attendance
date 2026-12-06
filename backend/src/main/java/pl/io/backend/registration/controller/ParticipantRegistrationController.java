package pl.io.backend.registration.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.io.backend.registration.dto.RegistrationResponse;
import pl.io.backend.registration.service.RegistrationManager;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ParticipantRegistrationController {
    private final RegistrationManager registrationManager;

    public ParticipantRegistrationController(RegistrationManager registrationManager) {
        this.registrationManager = registrationManager;
    }

    @PostMapping("/events/{eventId}/registrations")
    public ResponseEntity<RegistrationResponse> registerParticipant(@PathVariable UUID eventId, @RequestHeader("X-User-Id") UUID userId) {
        RegistrationResponse response = registrationManager.registerParticipant(userId, eventId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/users/me/registrations")
    public ResponseEntity<List<RegistrationResponse>> getMyRegistrations(@RequestHeader("X-User-Id") UUID userId) {
        List<RegistrationResponse> responses = registrationManager.getParticipantRegistrations(userId);
        return ResponseEntity.ok(responses);
    }
}
