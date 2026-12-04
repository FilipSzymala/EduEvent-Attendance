package pl.io.notifications.api;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnMissingBean(EventProvider.class)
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