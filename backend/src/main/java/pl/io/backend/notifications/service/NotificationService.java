package pl.io.backend.notifications.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.integration.provided.EventProvider;
import pl.io.backend.notifications.integration.NotificationSender;
import pl.io.backend.notifications.model.Notification;
import pl.io.backend.notifications.model.NotificationType;
import pl.io.backend.notifications.repository.NotificationRepository;

@Service
public class NotificationService implements NotificationSender {

    private final EventProvider eventProvider;
    private final NotificationRepository notificationRepository;
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public NotificationService(EventProvider eventProvider, NotificationRepository notificationRepository) {
        this.eventProvider = eventProvider;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public Notification sendNotification(UUID eventId, String type, String message) {
        return createNotification(eventId, type, message);
    }

    @Override
    @Transactional
    public Notification sendNotification(UUID eventId, UUID userId, String type, String message) {
        return createNotification(eventId, userId, type, message);
    }

    @Transactional
    public Notification createNotification(UUID eventId, String type, String message) {
        NotificationType parsedType = parseAndValidate(eventId, type, message);

        EventInfo event;
        try {
            event = eventProvider.getEvent(eventId);
        } catch (Exception e) {
            log.error("Błąd pobierania danych wydarzenia o ID: {}", eventId, e);
            throw new IllegalStateException("Błąd operacji: nie udało się pobrać danych wydarzenia", e);
        }

        if (event == null || event.ownerId() == null) {
            log.error("Nie znaleziono wydarzenia lub odbiorcy dla eventId={}", eventId);
            throw new IllegalArgumentException("Błędne dane wejściowe: brak powiązanego wydarzenia lub odbiorcy");
        }

        return saveNotification(eventId, event.ownerId(), parsedType, message);
    }

    @Transactional
    public Notification createNotification(UUID eventId, UUID userId, String type, String message) {
        if (userId == null) {
            log.error("Nieprawidłowy identyfikator użytkownika: userId={}", userId);
            throw new IllegalArgumentException("Błędne dane wejściowe: nieprawidłowy userId");
        }
        NotificationType parsedType = parseAndValidate(eventId, type, message);
        return saveNotification(eventId, userId, parsedType, message);
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotifications() {
        return notificationRepository.findAllOrderByCreatedAtDesc();
    }

    @Transactional
    public Notification getNotificationDetails(UUID notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> {
                    log.error("Nie znaleziono powiadomienia o ID={}", notificationId);
                    return new NoSuchElementException("Nie znaleziono powiadomienia o podanym ID");
                });

        if (!notification.isRead()) {
            notification.markAsRead();
            notificationRepository.save(notification);
        }

        return notification;
    }

    @Transactional
    public void markAsRead(UUID notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> {
                    log.error("Nie znaleziono powiadomienia do oznaczenia jako przeczytane: ID={}", notificationId);
                    return new NoSuchElementException("Nie znaleziono powiadomienia o podanym ID");
                });

        if (!notification.isRead()) {
            notification.markAsRead();
            notificationRepository.save(notification);
        }
    }

    private Notification saveNotification(UUID eventId, UUID userId, NotificationType type, String message) {
        Notification notification = new Notification();
        notification.setEventId(eventId);
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(buildTitle(type, eventId));
        notification.setMessage(message.trim());

        try {
            return notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Błąd zapisu powiadomienia do bazy danych (eventId={}, userId={})", eventId, userId, e);
            throw new IllegalStateException("Błąd operacji: nie udało się zapisać powiadomienia w bazie danych", e);
        }
    }

    private NotificationType parseAndValidate(UUID eventId, String type, String message) {
        if (eventId == null) {
            log.error("Nieprawidłowy identyfikator wydarzenia: eventId={}", eventId);
            throw new IllegalArgumentException("Błędne dane wejściowe: nieprawidłowy eventId");
        }
        if (type == null || type.isBlank()) {
            log.error("Typ powiadomienia jest pusty dla eventId={}", eventId);
            throw new IllegalArgumentException("Błędne dane wejściowe: brak typu powiadomienia");
        }
        if (message == null || message.isBlank()) {
            log.error("Treść powiadomienia jest pusta dla eventId={}", eventId);
            throw new IllegalArgumentException("Błędne dane wejściowe: brak treści powiadomienia");
        }

        try {
            return NotificationType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            log.error("Nieznany typ powiadomienia: '{}'", type, e);
            throw new IllegalArgumentException("Błędne dane wejściowe: nieznany typ powiadomienia", e);
        }
    }

    private String buildTitle(NotificationType type, UUID eventId) {
        EventInfo event = eventProvider.getEvent(eventId);
        String eventName = (event != null && event.name() != null) ? ": " + event.name() : "";
        String prefix = switch (type) {
            case REGISTRATION_CONFIRMED -> "Potwierdzenie zapisu na wydarzenie";
            case DATE_TIME_CHANGED -> "Zmiana daty lub godziny wydarzenia";
            case LOCATION_CHANGED -> "Zmiana lokalizacji wydarzenia";
            case DESCRIPTION_CHANGED -> "Aktualizacja opisu wydarzenia";
            case PROMOTED_FROM_WAITLIST -> "Przeniesienie z listy rezerwowej";
            case EVENT_CANCELLED -> "Odwołanie wydarzenia";
            case UPCOMING_EVENT_REMINDER -> "Przypomnienie o nadchodzącym wydarzeniu";
        };
        return prefix + eventName;
    }

}
