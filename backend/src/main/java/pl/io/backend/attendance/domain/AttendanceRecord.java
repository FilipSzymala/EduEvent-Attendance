package pl.io.backend.attendance.domain;

import java.time.Instant;
import java.util.UUID;

public record AttendanceRecord(UUID id, UUID dayId, UUID userId, Instant confirmedAt, AttendanceMethod method,
                     UUID confirmedBy, String note, Instant cancelledAt, UUID cancelledBy) {
    public boolean active() { return confirmedAt != null && cancelledAt == null; }
    public AttendanceStatus status(Instant now, Instant closesAt) {
        return active() ? AttendanceStatus.PRESENT : now.isBefore(closesAt) ? AttendanceStatus.PENDING : AttendanceStatus.ABSENT;
    }
}
