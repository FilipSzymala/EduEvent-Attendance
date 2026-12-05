package pl.io.backend.attendance.application;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;
import pl.io.backend.attendance.application.port.IdentityProvider;
import pl.io.backend.attendance.application.port.model.Actor;
import pl.io.backend.attendance.application.port.model.Event;
import pl.io.backend.attendance.application.port.model.Role;
import pl.io.backend.attendance.domain.AttendanceDay;

import static pl.io.backend.attendance.application.AttendanceException.Kind.*;

@Component
public class AttendancePolicy {
    public static final ZoneId ZONE = ZoneId.of("Europe/Warsaw");
    private final IdentityProvider identity;
    private final Clock clock;
    public AttendancePolicy(IdentityProvider identity, Clock clock) { this.identity = identity; this.clock = clock; }
    public Actor actor() {
        Actor actor = identity.currentActor();
        if (actor == null || actor.id() == null || actor.role() == null)
            throw new AttendanceException(UNAUTHENTICATED, "AUTHENTICATION_REQUIRED", "Authentication required");
        return actor;
    }
    public Actor organizer(Event event) {
        Actor actor = actor();
        if (actor.role() != Role.ADMIN && (actor.role() != Role.ORGANIZER || !actor.id().equals(event.organizerId())))
            throw new AttendanceException(FORBIDDEN, "EVENT_ACCESS_DENIED", "Only the event organizer or administrator may manage attendance");
        return actor;
    }
    public void admin() {
        if (actor().role() != Role.ADMIN)
            throw new AttendanceException(FORBIDDEN, "ADMIN_REQUIRED", "Administrator role required");
    }
    public void mutable(Event event) {
        if (event.cancelled()) throw new AttendanceException(CONFLICT, "EVENT_CANCELLED", "Event is cancelled");
        if (!clock.instant().isBefore(event.endsAt()))
            throw new AttendanceException(CONFLICT, "EVENT_ENDED", "Event has ended");
    }
    public boolean current(AttendanceDay day, Event event) {
        return sameInstant(day.eventStartsAt(), event.startsAt()) && sameInstant(day.eventEndsAt(), event.endsAt());
    }
    private boolean sameInstant(Instant left, Instant right) {
        return left == null ? right == null : right != null
                && left.truncatedTo(ChronoUnit.MICROS).equals(right.truncatedTo(ChronoUnit.MICROS));
    }
    // Days without a date snapshot remain reportable when their window fits the event.
    public boolean reportable(AttendanceDay day, Event event) {
        return current(day, event) || (day.eventStartsAt() == null && day.eventEndsAt() == null
                && !day.opensAt().isBefore(event.startsAt()) && !day.closesAt().isAfter(event.endsAt()));
    }
    public void configured(AttendanceDay day, Event event) {
        if (!current(day, event))
            throw new AttendanceException(CONFLICT, "RECONFIGURATION_REQUIRED", "Event dates changed; configure this day again");
    }
}
