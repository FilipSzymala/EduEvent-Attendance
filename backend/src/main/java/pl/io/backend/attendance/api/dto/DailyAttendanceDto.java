package pl.io.backend.attendance.api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record DailyAttendanceDto(UUID eventId, LocalDate date, long eligible, long present, long pending, long absent) {}
