package pl.io.backend.notifications.integration;

import java.util.UUID;

import pl.io.backend.notifications.model.Notification;

public interface NotificationSender {
    public Notification sendNotification(UUID eventId, String type, String message);

    public Notification sendNotification(UUID eventId, UUID userId, String type, String message);
}
