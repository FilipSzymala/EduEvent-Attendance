package pl.io.backend.attendance.api.dto;

import java.util.UUID;

public record AttendanceContextDto(UUID id, UUID eventId) {}
