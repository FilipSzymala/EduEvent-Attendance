package pl.io.backend.notifications.service;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.integration.provided.EventProvider;
import pl.io.backend.notifications.model.NotificationType;

@Component
public class UpcomingEventScheduler {
    private static final Duration REMINDER_WINDOW_START = Duration.ofMinutes(10);
    private static final Duration REMINDER_WINDOW_END = Duration.ofMinutes(11);

    private final NotificationService notificationService;
    private final EventProvider eventProvider;
    private final Clock clock;

    @Autowired
    public UpcomingEventScheduler(NotificationService notificationService, EventProvider eventProvider) {
        this(notificationService, eventProvider, Clock.systemDefaultZone());
    }

    UpcomingEventScheduler(NotificationService notificationService, EventProvider eventProvider, Clock clock) {
        this.notificationService = notificationService;
        this.eventProvider = eventProvider;
        this.clock = clock;
    }

    @Scheduled(fixedRate = 60_000)
    public void checkAndNotifyUpcomingEvents() {
        var now = clock.instant();
        List<EventInfo> events = eventProvider.getEvents(new EventFilter(
                null, now, null, null, null, null,
                Set.of(EventStatus.PUBLISHED, EventStatus.REGISTRATION_OPEN, EventStatus.REGISTRATION_CLOSED)));

        for (EventInfo event : events) {
            if (event == null || event.startDate() == null || event.id() == null) {
                continue;
            }

            Duration timeToEvent = Duration.between(now, event.startDate());
            if (timeToEvent.compareTo(REMINDER_WINDOW_START) >= 0
                    && timeToEvent.compareTo(REMINDER_WINDOW_END) < 0) {
                notificationService.sendNotification(
                        event.id(),
                        null,
                        NotificationType.UPCOMING_EVENT_REMINDER.name(),
                        "Wydarzenie " + event.name() + " rozpocznie się za 10 minut.");
            }
        }
    }
}
