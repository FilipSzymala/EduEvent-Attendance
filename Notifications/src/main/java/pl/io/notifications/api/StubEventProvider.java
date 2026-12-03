package pl.io.notifications.api;

import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnMissingBean(EventProvider.class)
public class StubEventProvider implements EventProvider {

    @Override
    public Event getEvent(int eventId) {
        return new Event(eventId, 1, "Przykładowe wydarzenie #" + eventId);
    }

    @Override
    public List<Event> getEvents(int userId) {
        return List.of();
    }
}