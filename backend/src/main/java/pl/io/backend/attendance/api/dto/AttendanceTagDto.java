package pl.io.backend.attendance.api.dto;

import java.util.UUID;

public record AttendanceTagDto(UUID id, UUID eventId, String name) {}
