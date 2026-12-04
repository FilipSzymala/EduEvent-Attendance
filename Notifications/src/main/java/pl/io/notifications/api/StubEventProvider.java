package pl.io.notifications.api;

import java.time.LocalDateTime;
import java.util.List;

public class StubEventProvider implements EventProvider {

    @Override
    public Event getEvent(int eventId) {
        return new Event(eventId, 1, "Przykładowe wydarzenie #" + eventId, LocalDateTime.now());
    }

    @Override
    public List<Event> getEvents() {
        return List.of();
    }
}