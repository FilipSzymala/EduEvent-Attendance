package pl.io.notifications.model;

import java.util.List;


public interface EventProvider {
    Event getEvent(int eventId);
    List<Event> getEvents(int userId);
}