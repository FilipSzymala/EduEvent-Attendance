package pl.io.notifications.service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import pl.io.notifications.api.Event;
import pl.io.notifications.api.EventProvider;
import pl.io.notifications.model.NotificationType;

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
        LocalDateTime now = LocalDateTime.now(clock);
        List<Event> events = eventProvider.getEvents();

        for (Event event : events) {
            if (event == null || event.dateTime() == null || event.id() <= 0 || event.userId() <= 0) {
                continue;
            }

            Duration timeToEvent = Duration.between(now, event.dateTime());
            if (timeToEvent.compareTo(REMINDER_WINDOW_START) >= 0
                    && timeToEvent.compareTo(REMINDER_WINDOW_END) < 0) {
                notificationService.sendNotification(
                        event.id(),
                        event.userId(),
                        NotificationType.UPCOMING_EVENT_REMINDER.name(),
                        "Wydarzenie " + event.name() + " rozpocznie się za 10 minut.");
            }
        }
    }
}
