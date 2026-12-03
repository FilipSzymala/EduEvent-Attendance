package pl.io.notifications.api;

import pl.io.notifications.model.Notification;

public interface NotificationSender {
    public Notification sendNotification(int eventId, String type, String message);

    public Notification sendNotification(int eventId, int userId, String type, String message);
}
