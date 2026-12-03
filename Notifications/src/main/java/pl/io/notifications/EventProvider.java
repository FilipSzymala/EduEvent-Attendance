package pl.io.notifications;

public interface EventProvider {
    Event getEvent(int eventId);
    List<Event> getEvents(int userId);
}