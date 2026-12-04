package pl.io.backend.attendance.api.dto;

import java.util.UUID;
import pl.io.backend.attendance.domain.AttendanceStatus;

public record AttendanceQuery(String name, UUID participantId, AttendanceStatus status, String tag, AttendanceSort sort,
                    boolean descending, int page, int size) {}
