package pl.io.backend.attendance.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record AttendanceDay(UUID id, UUID eventId, LocalDate date, Set<AttendanceMethod> methods,
                  Instant opensAt, Instant closesAt, Instant eventStartsAt, Instant eventEndsAt) {
    public AttendanceDay { methods = Set.copyOf(methods); }
}
