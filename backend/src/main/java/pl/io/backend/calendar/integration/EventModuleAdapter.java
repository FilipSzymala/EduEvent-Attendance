package pl.io.backend.calendar.integration;

import org.springframework.stereotype.Component;
import pl.io.backend.calendar.exceptions.CalendarEventNotFoundException;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.integration.provided.EventProvider;
import pl.io.backend.event.service.exception.EventNotFoundException;

import java.util.List;
import java.util.UUID;

@Component
public class EventModuleAdapter {

    private final EventProvider eventProvider;

    public EventModuleAdapter(EventProvider eventProvider) {
        this.eventProvider = eventProvider;
    }

    public List<EventInfo> getEvents(EventFilter filter) {
        return eventProvider.getEvents(filter);
    }

    public EventInfo getEvent(UUID eventId) {
        try {
            return eventProvider.getEvent(eventId);
        } catch (EventNotFoundException ex) {
            throw new CalendarEventNotFoundException(eventId);
        }
    }
}