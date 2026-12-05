package pl.io.backend.attendance.adapter.mock;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pl.io.backend.attendance.application.port.EventProviderInt;
import pl.io.backend.attendance.application.port.RegistrationProvider;
import pl.io.backend.attendance.application.port.model.Participant;

@Component
@Profile("dev")
public class MockAttendanceProviders implements RegistrationProvider {
    public static final UUID EVENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000101");
    public static final UUID ORGANIZER_ID = UUID.fromString("00000000-0000-0000-0000-000000000102");
    public static final UUID PARTICIPANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000103");
    private final EventProviderInt events;

    public MockAttendanceProviders(EventProviderInt events) { this.events = events; }

    @Override public List<Participant> mainList(UUID eventId) {
        events.get(eventId);
        return List.of(new Participant(PARTICIPANT_ID, "Uczestnik testowy"));
    }
    @Override public List<Participant> historicalMainList(UUID eventId, LocalDate date) {
        return mainList(eventId);
    }
    @Override public List<UUID> historicalEventIds(UUID userId) {
        return PARTICIPANT_ID.equals(userId) ? List.of(EVENT_ID) : List.of();
    }
}
