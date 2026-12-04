package pl.io.notifications.service;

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

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

import pl.io.notifications.api.Event;
import pl.io.notifications.api.EventProvider;
import pl.io.notifications.model.Notification;
import pl.io.notifications.model.NotificationType;
import pl.io.notifications.repository.NotificationRepository;

class NotificationServiceTest {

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
        when(eventProvider.getEvent(7)).thenReturn(new Event(
                7, 12, "Warsztaty", LocalDateTime.of(2026, 12, 4, 14, 0)));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification result = notificationService.sendNotification(
                7, 12, "registration_confirmed", "  Zapisano na wydarzenie.  ");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());

        Notification saved = captor.getValue();
        assertSame(saved, result);
        assertEquals(7, saved.getEventId());
        assertEquals(12, saved.getUserId());
        assertEquals(NotificationType.REGISTRATION_CONFIRMED, saved.getType());
        assertEquals("Potwierdzenie zapisu na wydarzenie: Warsztaty", saved.getTitle());
        assertEquals("Zapisano na wydarzenie.", saved.getMessage());
        assertFalse(saved.isRead());
    }

    @Test
    void sendsNotificationForEventOwnerWhenUserIdIsOmitted() {
        when(eventProvider.getEvent(7)).thenReturn(new Event(
                7, 42, "Konferencja", LocalDateTime.of(2026, 12, 10, 10, 0)));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification saved = notificationService.sendNotification(
                7, "EVENT_CANCELLED", "Wydarzenie zostało odwołane.");

        assertEquals(7, saved.getEventId());
        assertEquals(42, saved.getUserId());
        assertEquals(NotificationType.EVENT_CANCELLED, saved.getType());
        assertEquals("Odwołanie wydarzenia: Konferencja", saved.getTitle());
    }

    @Test
    void throwsWhenEventNotFoundForThreeArgumentSendNotification() {
        when(eventProvider.getEvent(99)).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> notificationService.sendNotification(99, "EVENT_CANCELLED", "Odwołano."));
        verifyNoInteractions(notificationRepository);
    }

    @Test
    void wrapsExceptionWhenEventProviderFails() {
        when(eventProvider.getEvent(7)).thenThrow(new RuntimeException("Service unavailable"));

        assertThrows(IllegalStateException.class,
                () -> notificationService.sendNotification(7, "LOCATION_CHANGED", "Nowa sala."));
        verifyNoInteractions(notificationRepository);
    }

    @ParameterizedTest
    @CsvSource({
            "0, 12, REGISTRATION_CONFIRMED, Treść",
            "7, 0, REGISTRATION_CONFIRMED, Treść",
            "7, 12, UNKNOWN_TYPE, Treść",
            "7, 12, '', Treść",
            "7, 12, REGISTRATION_CONFIRMED, '   '"
    })
    void rejectsInvalidInputParameters(int eventId, int userId, String type, String message) {
        assertThrows(IllegalArgumentException.class,
                () -> notificationService.sendNotification(eventId, userId, type, message));
        verifyNoInteractions(notificationRepository);
    }

    @Test
    void wrapsDatabaseExceptionOnSaveFailure() {
        when(eventProvider.getEvent(7)).thenReturn(new Event(
                7, 12, "Warsztaty", LocalDateTime.of(2026, 12, 4, 14, 0)));
        when(notificationRepository.save(any(Notification.class)))
                .thenThrow(new RuntimeException("Connection refused"));

        assertThrows(IllegalStateException.class,
                () -> notificationService.sendNotification(7, 12, "DATE_TIME_CHANGED", "Nowy termin."));
    }

    @Test
    void returnsNotificationsSortedFromRepository() {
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
        notification.setId(5);
        assertFalse(notification.isRead());
        when(notificationRepository.findById(5)).thenReturn(Optional.of(notification));

        Notification result = notificationService.getNotificationDetails(5);

        assertSame(notification, result);
        assertTrue(notification.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    void doesNotResaveAlreadyReadNotification() {
        Notification notification = new Notification();
        notification.setId(5);
        notification.markAsRead();
        when(notificationRepository.findById(5)).thenReturn(Optional.of(notification));

        notificationService.markAsRead(5);

        assertTrue(notification.isRead());
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void throwsNoSuchElementExceptionWhenNotificationDoesNotExist() {
        when(notificationRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> notificationService.getNotificationDetails(404));
        assertThrows(NoSuchElementException.class, () -> notificationService.markAsRead(404));
    }
}