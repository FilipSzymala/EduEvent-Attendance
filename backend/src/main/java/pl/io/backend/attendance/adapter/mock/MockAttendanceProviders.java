package pl.io.backend.attendance.adapter.mock;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pl.io.backend.attendance.application.AttendanceException.Kind;
import pl.io.backend.attendance.application.AttendanceException;
import pl.io.backend.attendance.application.port.EventProvider;
import pl.io.backend.attendance.application.port.IdentityProvider;
import pl.io.backend.attendance.application.port.RegistrationProvider;
import pl.io.backend.attendance.application.port.model.Actor;
import pl.io.backend.attendance.application.port.model.Event;
import pl.io.backend.attendance.application.port.model.Participant;
import pl.io.backend.attendance.application.port.model.Role;

@Component
@Profile("dev")
public class MockAttendanceProviders implements IdentityProvider, EventProvider, RegistrationProvider {
    public static final UUID EVENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000101");
    public static final UUID ORGANIZER_ID = UUID.fromString("00000000-0000-0000-0000-000000000102");
    public static final UUID PARTICIPANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000103");
    private final HttpServletRequest request;

    public MockAttendanceProviders(HttpServletRequest request) { this.request = request; }

    @Override public Actor currentActor() {
        try {
            return new Actor(UUID.fromString(request.getHeader("X-Dev-User-Id")),
                    Role.valueOf(request.getHeader("X-Dev-Role")));
        } catch (RuntimeException e) {
            throw new AttendanceException(Kind.UNAUTHENTICATED, "AUTHENTICATION_REQUIRED", "Missing or invalid development identity");
        }
    }
    @Override public Event get(UUID eventId) {
        if (!EVENT_ID.equals(eventId)) throw new AttendanceException(Kind.NOT_FOUND, "EVENT_NOT_FOUND", "Event not found");
        return new Event(EVENT_ID, ORGANIZER_ID, Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2030-01-01T00:00:00Z"), false);
    }
    @Override public List<Participant> mainList(UUID eventId) {
        get(eventId);
        return List.of(new Participant(PARTICIPANT_ID, "Uczestnik testowy"));
    }
    @Override public List<Participant> historicalMainList(UUID eventId, LocalDate date) {
        return mainList(eventId);
    }
    @Override public List<UUID> historicalEventIds(UUID userId) {
        return PARTICIPANT_ID.equals(userId) ? List.of(EVENT_ID) : List.of();
    }
}
