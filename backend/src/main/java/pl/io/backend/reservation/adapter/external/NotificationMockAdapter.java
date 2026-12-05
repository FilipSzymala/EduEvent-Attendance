package pl.io.backend.reservation.adapter.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NotificationMockAdapter implements NotificationPort {
    private static final Logger log = LoggerFactory.getLogger(NotificationMockAdapter.class);
    @Override
    public void sendMainListConfirmation(UUID userId, UUID eventId) {
        log.info("[MOCK Notification] Sent MAIN_LIST confirmation email to user={} for event={}", userId, eventId);
    }

    @Override
    public void sendWaitingListConfirmation(UUID userId, UUID eventId, int queuePosition) {
        log.info("[MOCK Notification] Sent WAITING_LIST confirmation email to user={} for event={} (position={})", userId, eventId, queuePosition);
    }

    @Override
    public void sendPromotionNotification(UUID userId, UUID eventId) {
        log.info("[MOCK Notification] Sent promotion email (WAITING_LIST -> MAIN_LIST) to user={} for event={}", userId, eventId);
    }
}
