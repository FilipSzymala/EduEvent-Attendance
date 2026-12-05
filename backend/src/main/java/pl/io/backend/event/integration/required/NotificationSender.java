package pl.io.backend.event.integration.required;

import java.util.UUID;

public interface NotificationSender {

    void sendNotification(UUID eventId, EventNotificationType type, String message);
}
