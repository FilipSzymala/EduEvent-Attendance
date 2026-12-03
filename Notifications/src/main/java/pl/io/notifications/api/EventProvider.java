package pl.io.notifications.api;

import java.util.List;

public interface EventProvider {
    public Event getEvent(int eventId);

    public List<Event> getEvents(int userId);
}