package pl.io.notifications;

public interface NotificationSender {
    Notification sendNotification(int eventId, String type, String message);
    Notification sendNotification(int eventId, int userId, String type, String message);
}
