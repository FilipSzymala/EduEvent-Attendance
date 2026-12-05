package pl.io.backend.attendance.api.dto;

import java.util.UUID;

public record AttendanceStatisticsDto(long eligiblePersonDays, long presentPersonDays, Double attendanceRate,
                         java.util.Map<UUID, Long> confirmedByEvent) {}
