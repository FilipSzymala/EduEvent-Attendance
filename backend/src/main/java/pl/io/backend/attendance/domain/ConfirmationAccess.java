package pl.io.backend.attendance.domain;

import java.time.Instant;
import java.util.UUID;

public record ConfirmationAccess(UUID id, UUID dayId, AttendanceMethod method, String tokenHash, Instant expiresAt, boolean revoked) {}
