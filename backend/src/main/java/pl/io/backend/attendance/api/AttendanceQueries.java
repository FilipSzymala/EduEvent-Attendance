package pl.io.backend.attendance.api;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import pl.io.backend.attendance.api.dto.AttendanceHistoryDayDto;
import pl.io.backend.attendance.api.dto.AttendanceStatisticsDto;
import pl.io.backend.attendance.api.dto.DailyAttendanceDto;

/** Data owned by attendance. Report layout, categories and CSV belong to the reporting module. */
public interface AttendanceQueries {
    List<DailyAttendanceDto> read(UUID eventId);
    List<AttendanceHistoryDayDto> findByUserId(UUID userId);
    AttendanceStatisticsDto statistics(Instant from, Instant to);
}
