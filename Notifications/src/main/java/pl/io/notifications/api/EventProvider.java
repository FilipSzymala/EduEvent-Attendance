package pl.io.notifications.api;

import java.util.List;

public interface EventProvider {
    Event getEvent(int eventId);

    List<Event> getEvents();
}