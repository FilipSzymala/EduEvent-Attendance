package pl.io.notifications.model;

import java.util.List;

public class NotificationCenterController {
    private final NotificationService notificationService;

    public NotificationCenterController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public List<Notification> getNotifications() {
        // TODO: actual implementation
        return List.of();
    }

    public Notification openNotification(int notificationId) {
        Notification notification = new Notification();
        // TODO: actual implementation
        return notification;
    }

    public void markAsRead(int notificationId) {
        // TODO: actual implementation
    }
}
