package pl.io.backend.event.integration.provided;

import java.util.List;
import java.util.UUID;

public interface EventProvider {

    EventInfo getEvent(UUID eventId);

    List<EventInfo> getEvents(EventFilter filters);
}