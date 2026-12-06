package pl.io.backend.notifications.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.integration.provided.EventProvider;
import pl.io.backend.notifications.model.NotificationType;

class UpcomingEventSchedulerTest {
    private static final Instant NOW = Instant.parse("2026-12-04T14:00:00Z");
    private static final UUID EVENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000007");
    private static final UUID OWNER_ID = UUID.fromString("00000000-0000-0000-0000-000000000012");

    @Test
    void sendsReminderForEventWithinTenMinuteWindow() {
        NotificationService notificationService = mock(NotificationService.class);
        EventProvider eventProvider = mock(EventProvider.class);
        EventInfo upcomingEvent = event(EVENT_ID, OWNER_ID, "Warsztaty", NOW.plusSeconds(630));
        when(eventProvider.getEvents(any(EventFilter.class))).thenReturn(List.of(upcomingEvent));
        UpcomingEventScheduler scheduler = new UpcomingEventScheduler(
                notificationService, eventProvider, Clock.fixed(NOW, ZoneOffset.UTC));

        scheduler.checkAndNotifyUpcomingEvents();

        verify(notificationService).sendNotification(
                EVENT_ID,
                null,
                NotificationType.UPCOMING_EVENT_REMINDER.name(),
                "Wydarzenie Warsztaty rozpocznie się za 10 minut.");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void doesNotSendReminderOutsideTenMinuteWindow() {
        NotificationService notificationService = mock(NotificationService.class);
        EventProvider eventProvider = mock(EventProvider.class);
        when(eventProvider.getEvents(any(EventFilter.class))).thenReturn(List.of(
                event(EVENT_ID, OWNER_ID, "Za wcześnie", NOW.plusSeconds(599)),
                event(UUID.randomUUID(), UUID.randomUUID(), "Za późno", NOW.plusSeconds(660))));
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

    private static EventInfo event(UUID eventId, UUID ownerId, String name, Instant startDate) {
        return new EventInfo(eventId, name, null, null, 0, startDate, startDate.plusSeconds(3600), ownerId,
                EventStatus.PUBLISHED, null, null, null, Set.of(), List.of(), List.of());
    }
}