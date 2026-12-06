package pl.io.backend.admin.dto;

import pl.io.backend.attendance.domain.AttendanceStatus;

import java.util.Map;
import java.util.UUID;

public record UserActivity(
        UUID userId,
        long totalEvents,
        long totalAttendanceDays,
        long presentDays,
        long absentDays,
        long pendingDays,
        Double attendanceRate,
        Map<AttendanceStatus, Long> attendanceByStatus
) {
}
