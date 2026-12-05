package pl.io.backend.attendance.domain;

import java.util.UUID;

public record Attendance(UUID id, UUID eventId) {}
