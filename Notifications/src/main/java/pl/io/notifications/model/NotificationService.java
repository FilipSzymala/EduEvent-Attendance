package pl.io.notifications.model;

import org.springframework.stereotype.Service;

@Service
public class NotificationService implements NotificationSender {

    EventProvider eventProvider;

    public NotificationService(EventProvider eventProvider) {
        this.eventProvider = eventProvider;
    }

    @Override
    public Notification sendNotification(int eventId, String type, String message) {
        Notification notification = new Notification();
        // TODO: actual implementation
        return notification;
    }

    @Override
    public Notification sendNotification(int eventId, int userId, String type, String message) {
        Notification notification = new Notification();
        // TODO: actual implementation
        return notification;
    }
}
