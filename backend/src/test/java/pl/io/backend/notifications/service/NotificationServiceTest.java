package pl.io.backend.notifications.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.integration.provided.EventProvider;
import pl.io.backend.notifications.model.Notification;
import pl.io.backend.notifications.model.NotificationType;
import pl.io.backend.notifications.repository.NotificationRepository;

class NotificationServiceTest {
    private static final UUID EVENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000007");
    private static final UUID OWNER_ID = UUID.fromString("00000000-0000-0000-0000-000000000012");
    private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000042");
    private static final UUID NOTIFICATION_ID = UUID.fromString("00000000-0000-0000-0000-000000000005");

    private EventProvider eventProvider;
    private NotificationRepository notificationRepository;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        eventProvider = mock(EventProvider.class);
        notificationRepository = mock(NotificationRepository.class);
        notificationService = new NotificationService(eventProvider, notificationRepository);
    }

    @Test
    void savesNotificationWithBuiltTitleAndUnreadStatusForProvidedUser() {
        when(eventProvider.getEvent(EVENT_ID)).thenReturn(event(EVENT_ID, USER_ID, "Warsztaty"));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification result = notificationService.sendNotification(
                EVENT_ID, USER_ID, "registration_confirmed", "  Zapisano na wydarzenie.  ");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());

        Notification saved = captor.getValue();
        assertSame(saved, result);
        assertEquals(EVENT_ID, saved.getEventId());
        assertEquals(USER_ID, saved.getUserId());
        assertEquals(NotificationType.REGISTRATION_CONFIRMED, saved.getType());
        assertEquals("Potwierdzenie zapisu na wydarzenie: Warsztaty", saved.getTitle());
        assertEquals("Zapisano na wydarzenie.", saved.getMessage());
        assertFalse(saved.isRead());
    }

    @Test
    void sendsNotificationForEventOwnerWhenUserIdIsOmitted() {
        when(eventProvider.getEvent(EVENT_ID)).thenReturn(event(EVENT_ID, OWNER_ID, "Konferencja"));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification saved = notificationService.sendNotification(
                EVENT_ID, "EVENT_CANCELLED", "Wydarzenie zostało odwołane.");

        assertEquals(EVENT_ID, saved.getEventId());
        assertEquals(OWNER_ID, saved.getUserId());
        assertEquals(NotificationType.EVENT_CANCELLED, saved.getType());
        assertEquals("Odwołanie wydarzenia: Konferencja", saved.getTitle());
    }

    @Test
    void throwsWhenEventNotFoundForThreeArgumentSendNotification() {
        when(eventProvider.getEvent(EVENT_ID)).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> notificationService.sendNotification(EVENT_ID, "EVENT_CANCELLED", "Odwołano."));
        verifyNoInteractions(notificationRepository);
    }

    @Test
    void wrapsExceptionWhenEventProviderFails() {
        when(eventProvider.getEvent(EVENT_ID)).thenThrow(new RuntimeException("Service unavailable"));

        assertThrows(IllegalStateException.class,
                () -> notificationService.sendNotification(EVENT_ID, "LOCATION_CHANGED", "Nowa sala."));
        verifyNoInteractions(notificationRepository);
    }

    @Test
    void rejectsInvalidInputParameters() {
        assertThrows(IllegalArgumentException.class,
                () -> notificationService.sendNotification(null, USER_ID, "REGISTRATION_CONFIRMED", "Treść"));
        assertThrows(IllegalArgumentException.class,
                () -> notificationService.sendNotification(EVENT_ID, null, "REGISTRATION_CONFIRMED", "Treść"));
        assertThrows(IllegalArgumentException.class,
                () -> notificationService.sendNotification(EVENT_ID, USER_ID, "UNKNOWN_TYPE", "Treść"));
        assertThrows(IllegalArgumentException.class,
                () -> notificationService.sendNotification(EVENT_ID, USER_ID, "", "Treść"));
        assertThrows(IllegalArgumentException.class,
                () -> notificationService.sendNotification(EVENT_ID, USER_ID, "REGISTRATION_CONFIRMED", "   "));
        verifyNoInteractions(notificationRepository);
    }

    @Test
    void wrapsDatabaseExceptionOnSaveFailure() {
        when(eventProvider.getEvent(EVENT_ID)).thenReturn(event(EVENT_ID, USER_ID, "Warsztaty"));
        when(notificationRepository.save(any(Notification.class)))
                .thenThrow(new RuntimeException("Connection refused"));

        assertThrows(IllegalStateException.class,
                () -> notificationService.sendNotification(EVENT_ID, USER_ID, "DATE_TIME_CHANGED", "Nowy termin."));
    }

    private static EventInfo event(UUID eventId, UUID ownerId, String name) {
        return new EventInfo(eventId, name, null, null, 0, null, null, ownerId, EventStatus.PUBLISHED,
                null, null, null, Set.of(), List.of(), List.of());
    }

    @Test
    void returnsAllNotificationsSortedFromRepository() {
        Notification first = new Notification();
        Notification second = new Notification();
        when(notificationRepository.findAllOrderByCreatedAtDesc()).thenReturn(List.of(first, second));

        List<Notification> result = notificationService.getNotifications();

        assertEquals(List.of(first, second), result);
        verify(notificationRepository).findAllOrderByCreatedAtDesc();
    }

    @Test
    void marksUnreadNotificationAsReadWhenOpeningDetails() {
        Notification notification = new Notification();
        notification.setId(NOTIFICATION_ID);
        assertFalse(notification.isRead());
        when(notificationRepository.findById(NOTIFICATION_ID)).thenReturn(Optional.of(notification));

        Notification result = notificationService.getNotificationDetails(NOTIFICATION_ID);

        assertSame(notification, result);
        assertTrue(notification.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    void doesNotResaveAlreadyReadNotification() {
        Notification notification = new Notification();
        notification.setId(NOTIFICATION_ID);
        notification.markAsRead();
        when(notificationRepository.findById(NOTIFICATION_ID)).thenReturn(Optional.of(notification));

        notificationService.markAsRead(NOTIFICATION_ID);

        assertTrue(notification.isRead());
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void throwsNoSuchElementExceptionWhenNotificationDoesNotExist() {
        UUID missingId = UUID.fromString("00000000-0000-0000-0000-000000000404");
        when(notificationRepository.findById(missingId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> notificationService.getNotificationDetails(missingId));
        assertThrows(NoSuchElementException.class, () -> notificationService.markAsRead(missingId));
    }
}