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
        return notificationService.getNotifications();
    }

    public Notification openNotification(int notificationId) {
        return notificationService.getNotificationDetails(notificationId);
    }

    public void markAsRead(int notificationId) {
        notificationService.markAsRead(notificationId);
    }
}
