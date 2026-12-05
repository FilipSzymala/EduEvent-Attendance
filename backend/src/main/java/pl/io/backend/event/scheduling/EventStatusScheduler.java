package pl.io.backend.event.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import pl.io.backend.event.service.EventStatusUpdater;

import java.time.Instant;

@Configuration
@EnableScheduling
public class EventStatusScheduler {

    private static final Logger log = LoggerFactory.getLogger(EventStatusScheduler.class);

    private final EventStatusUpdater statusUpdater;

    public EventStatusScheduler(EventStatusUpdater statusUpdater) {
        this.statusUpdater = statusUpdater;
    }

    @Scheduled(initialDelay = 10_000, fixedDelay = 60_000)
    public void updateStatuses() {
        int changed = statusUpdater.updateStatuses(Instant.now());
        if (changed > 0) {
            log.info("Automatycznie zmieniono status {} wydarzeń", changed);
        }
    }
}