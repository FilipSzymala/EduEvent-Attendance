package pl.io.notifications.service;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import pl.io.notifications.api.Event;
import pl.io.notifications.api.EventProvider;
import pl.io.notifications.model.NotificationType;

class UpcomingEventSchedulerTest {
    private static final Instant NOW = Instant.parse("2026-12-04T14:00:00Z");

    @Test
    void sendsReminderForEventWithinTenMinuteWindow() {
        NotificationService notificationService = mock(NotificationService.class);
        EventProvider eventProvider = mock(EventProvider.class);
        Event upcomingEvent = new Event(
                7,
                12,
                "Warsztaty",
                LocalDateTime.ofInstant(NOW, ZoneOffset.UTC).plusMinutes(10).plusSeconds(30));
        when(eventProvider.getEvents()).thenReturn(List.of(upcomingEvent));
        UpcomingEventScheduler scheduler = new UpcomingEventScheduler(
                notificationService, eventProvider, Clock.fixed(NOW, ZoneOffset.UTC));

        scheduler.checkAndNotifyUpcomingEvents();

        verify(notificationService).sendNotification(
                7,
                12,
                NotificationType.UPCOMING_EVENT_REMINDER.name(),
                "Wydarzenie Warsztaty rozpocznie się za 10 minut.");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void doesNotSendReminderOutsideTenMinuteWindow() {
        NotificationService notificationService = mock(NotificationService.class);
        EventProvider eventProvider = mock(EventProvider.class);
        LocalDateTime now = LocalDateTime.ofInstant(NOW, ZoneOffset.UTC);
        when(eventProvider.getEvents()).thenReturn(List.of(
                new Event(1, 2, "Za wcześnie", now.plusMinutes(9).plusSeconds(59)),
                new Event(3, 4, "Za późno", now.plusMinutes(11))));
        UpcomingEventScheduler scheduler = new UpcomingEventScheduler(
                notificationService, eventProvider, Clock.fixed(NOW, ZoneOffset.UTC));

        scheduler.checkAndNotifyUpcomingEvents();

        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void doesNothingWhenNoEventsAreReturned() {
        NotificationService notificationService = mock(NotificationService.class);
        EventProvider eventProvider = mock(EventProvider.class);
        UpcomingEventScheduler scheduler = new UpcomingEventScheduler(notificationService, eventProvider, Clock.fixed(NOW, ZoneOffset.UTC));

        scheduler.checkAndNotifyUpcomingEvents();

        verifyNoInteractions(notificationService);
    }
}