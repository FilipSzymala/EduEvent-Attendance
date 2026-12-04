package pl.io.backend.attendance.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import pl.io.backend.attendance.domain.AttendanceMethod;

public record AttendanceDayDto(UUID id, UUID eventId, LocalDate date, Set<AttendanceMethod> methods, Instant opensAt,
                      Instant closesAt, boolean configurationCurrent) {}
