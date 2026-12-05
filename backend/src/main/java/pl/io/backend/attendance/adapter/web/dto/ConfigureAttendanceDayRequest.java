package pl.io.backend.attendance.adapter.web.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Set;
import pl.io.backend.attendance.domain.AttendanceMethod;

public record ConfigureAttendanceDayRequest(@NotEmpty Set<@NotNull AttendanceMethod> methods, @NotNull Instant opensAt, @NotNull Instant closesAt) {}
