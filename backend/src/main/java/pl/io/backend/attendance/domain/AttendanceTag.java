package pl.io.backend.attendance.domain;

import java.util.UUID;

public record AttendanceTag(UUID id, UUID eventId, String name) {}
