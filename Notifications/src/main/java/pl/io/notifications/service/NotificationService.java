package pl.io.notifications.service;

import java.util.List;

import org.springframework.stereotype.Service;

import pl.io.notifications.api.EventProvider;
import pl.io.notifications.api.NotificationSender;
import pl.io.notifications.model.Notification;

@Service
public class NotificationService implements NotificationSender {

    private final EventProvider eventProvider;

    public NotificationService(EventProvider eventProvider) {
        this.eventProvider = eventProvider;
    }

    @Override
    public Notification sendNotification(int eventId, String type, String message) {
        return createNotification(eventId, type, message);
    }

    @Override
    public Notification sendNotification(int eventId, int userId, String type, String message) {
        return createNotification(eventId, userId, type, message);
    }

    public Notification createNotification(int eventId, String type, String message) {
        Notification notification = new Notification();
        // TODO: actual implementation
        return notification;
    }

    public Notification createNotification(int eventId, int userId, String type, String message) {
        Notification notification = new Notification();
        // TODO: actual implementation
        return notification;
    }

    public List<Notification> getNotifications() {
        // TODO: actual implementation
        return List.of();
    }

    public Notification getNotificationDetails(int notifcationId) {
        Notification notification = new Notification();
        // TODO: actual implementation
        return notification;
    }

    public void markAsRead(int notificationId) {
        // TODO: actual implementation
    }
}
