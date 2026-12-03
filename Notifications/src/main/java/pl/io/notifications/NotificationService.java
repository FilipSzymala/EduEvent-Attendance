package pl.io.notifications;

import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    EventProvider eventProvider;

    public NotificationService(EventProvider eventProvider) {
        this.eventProvider = eventProvider;
    }
}
