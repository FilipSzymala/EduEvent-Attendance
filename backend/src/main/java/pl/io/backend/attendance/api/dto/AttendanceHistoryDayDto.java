package pl.io.backend.attendance.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import pl.io.backend.attendance.domain.AttendanceMethod;
import pl.io.backend.attendance.domain.AttendanceStatus;

public record AttendanceHistoryDayDto(UUID eventId, LocalDate date, AttendanceStatus status, Instant confirmedAt, AttendanceMethod method) {}
