package pl.io.backend.registration.adapter.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CalendarMockAdapter implements CalendarPort {
    private static final Logger log = LoggerFactory.getLogger(CalendarMockAdapter.class);

    @Override
    public void addScheduleEntry(UUID userId, UUID eventId) {
        log.info("[MOCK Calendar] Added schedule entry for user={} and event={}", userId, eventId);
    }

    @Override
    public void removeScheduleEntry(UUID userId, UUID eventId) {
        log.info("[MOCK Calendar] Removed schedule entry for user={} and event={}", userId, eventId);
    }
}
