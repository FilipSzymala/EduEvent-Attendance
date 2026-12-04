package pl.io.backend.attendance.adapter.web.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import pl.io.backend.attendance.domain.AttendanceMethod;

public record IssueConfirmationAccessRequest(@NotNull AttendanceMethod method, @NotNull Instant expiresAt) {}
