package pl.io.notifications.model;

public class UpcomingEventScheduler {
    private final NotificationService notificationService;
    private final EventProvider eventProvider;

    public UpcomingEventScheduler(NotificationService notificationService, EventProvider eventProvider) {
        this.notificationService = notificationService;
        this.eventProvider = eventProvider;
    }

    public void checkAndNotifyUpcomingEvents() {
        // TODO: actual implementation
    }
}
