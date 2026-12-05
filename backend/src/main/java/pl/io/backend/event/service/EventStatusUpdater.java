package pl.io.backend.event.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.event.domain.Event;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.repository.EventRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

import static pl.io.backend.event.domain.enums.EventStatus.*;

@Service
@Transactional
public class EventStatusUpdater {

    private static final Set<EventStatus> STARTABLE = Set.of(PUBLISHED, REGISTRATION_OPEN, REGISTRATION_CLOSED);

    private final EventRepository eventRepository;
    private final Duration archiveAfter;

    public EventStatusUpdater(EventRepository eventRepository,
                              @Value("${eduevent.events.archive-after-days:7}") int archiveAfterDays) {
        this.eventRepository = eventRepository;
        this.archiveAfter = Duration.ofDays(archiveAfterDays);
    }

    public int updateStatuses(Instant now) {
        int changed = 0;

        for (Event event : eventRepository.findByStatusInAndStartDateLessThanEqual(STARTABLE, now)) {
            event.setStatus(IN_PROGRESS);
            changed++;
        }

        for (Event event : eventRepository.findByStatusAndEndDateLessThanEqual(IN_PROGRESS, now)) {
            event.setStatus(ENDED);
            changed++;
        }

        for (Event event : eventRepository.findByStatusAndEndDateLessThanEqual(ENDED, now.minus(archiveAfter))) {
            event.setStatus(ARCHIVED);
            changed++;
        }

        return changed;
    }
}