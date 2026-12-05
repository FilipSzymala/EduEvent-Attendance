package pl.io.backend.admin.dto;

import pl.io.backend.event.domain.enums.EventStatus;

import java.util.Map;
import java.util.UUID;

public record OrganizerActivity(
        UUID organizerId,
        long totalEvents,
        long activeEvents,
        long endedEvents,
        long cancelledEvents,
        Map<EventStatus, Long> eventsByStatus
) {
}
