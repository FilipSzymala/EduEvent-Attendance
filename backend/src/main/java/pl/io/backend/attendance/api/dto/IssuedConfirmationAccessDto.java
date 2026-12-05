package pl.io.backend.attendance.api.dto;

import java.time.Instant;
import java.util.UUID;
import pl.io.backend.attendance.domain.AttendanceMethod;

public record IssuedConfirmationAccessDto(UUID id, AttendanceMethod method, String token, String confirmationPath, Instant expiresAt) {}
