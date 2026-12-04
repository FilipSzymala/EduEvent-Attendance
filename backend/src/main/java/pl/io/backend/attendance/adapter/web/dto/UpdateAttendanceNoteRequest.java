package pl.io.backend.attendance.adapter.web.dto;

import jakarta.validation.constraints.Size;

public record UpdateAttendanceNoteRequest(@Size(max = 2000) String note) {}
