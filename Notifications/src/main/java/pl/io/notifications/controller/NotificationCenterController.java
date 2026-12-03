package pl.io.notifications.controller;

import java.util.List;

import pl.io.notifications.model.Notification;
import pl.io.notifications.service.NotificationService;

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
