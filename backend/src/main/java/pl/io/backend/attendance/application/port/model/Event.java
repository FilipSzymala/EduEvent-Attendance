package pl.io.backend.attendance.application.port.model;

import java.time.Instant;
import java.util.UUID;

public record Event(UUID id, UUID organizerId, Instant startsAt, Instant endsAt, boolean cancelled) {}
