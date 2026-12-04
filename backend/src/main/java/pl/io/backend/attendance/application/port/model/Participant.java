package pl.io.backend.attendance.application.port.model;

import java.util.UUID;

public record Participant(UUID id, String displayName) {}
