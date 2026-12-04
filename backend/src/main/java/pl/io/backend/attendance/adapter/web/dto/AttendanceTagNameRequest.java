package pl.io.backend.attendance.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AttendanceTagNameRequest(@NotBlank @Size(max = 80) String name) {}
