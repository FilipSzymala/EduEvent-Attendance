package pl.io.backend.attendance.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import pl.io.backend.attendance.domain.AttendanceMethod;
import pl.io.backend.attendance.domain.AttendanceStatus;

public record AttendanceEntryDto(UUID userId, String displayName, AttendanceStatus status, Instant confirmedAt, AttendanceMethod method,
                    UUID confirmedBy, Instant cancelledAt, UUID cancelledBy, String note, List<String> tags) {}
