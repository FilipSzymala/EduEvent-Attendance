package pl.io.notifications.model;

public interface NotificationSender {
    Notification sendNotification(int eventId, String type, String message);
    Notification sendNotification(int eventId, int userId, String type, String message);
}
