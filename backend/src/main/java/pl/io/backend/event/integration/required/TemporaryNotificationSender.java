package pl.io.backend.event.integration.required;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class TemporaryNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(TemporaryNotificationSender.class);

    @Override
    public void sendNotification(UUID eventId, EventNotificationType type, String message) {
        log.info("[POWIADOMIENIE] wydarzenie={} typ={} treść={}", eventId, type, message);
    }
}