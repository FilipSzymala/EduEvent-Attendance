package pl.io.notifications.model;

public interface NotificationSender {
    public Notification sendNotification(int eventId, String type, String message);

    public Notification sendNotification(int eventId, int userId, String type, String message);
}
