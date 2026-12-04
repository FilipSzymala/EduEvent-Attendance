package pl.io.notifications.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pl.io.notifications.api.Event;
import pl.io.notifications.api.EventProvider;
import pl.io.notifications.model.Notification;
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
    void savesNotificationForProvidedUser() {
        when(eventProvider.getEvent(7)).thenReturn(new Event(
                7, 12, "Warsztaty", LocalDateTime.of(2026, 12, 4, 14, 0)));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        NotificationService notificationService = new NotificationService(eventProvider, notificationRepository);

        notificationService.sendNotification(7, 12, "UPCOMING_EVENT_REMINDER", "Wydarzenie za 10 minut.");

        verify(notificationRepository).save(any(Notification.class));
    }
}