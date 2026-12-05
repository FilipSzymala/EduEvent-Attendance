package pl.io.backend.attendance.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import pl.io.backend.attendance.domain.AttendanceMethod;

public record ConfirmationAccessPreviewDto(UUID eventId, LocalDate date, AttendanceMethod method, Instant opensAt, Instant closesAt, Instant expiresAt) {}
