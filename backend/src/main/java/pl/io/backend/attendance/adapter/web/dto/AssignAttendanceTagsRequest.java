package pl.io.backend.attendance.adapter.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record AssignAttendanceTagsRequest(@NotNull @Size(max = 100) List<@NotNull UUID> tagIds) {}
