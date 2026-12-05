package pl.io.backend.reservation.adapter.external;

import java.util.UUID;

public interface NotificationPort {
    void sendMainListConfirmation(UUID userId, UUID eventId);
    void sendWaitingListConfirmation(UUID userId, UUID eventId, int queuePosition);
    void sendPromotionNotification(UUID userId, UUID eventId);
}
