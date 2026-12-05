package pl.io.backend.event.integration.provided;

import pl.io.backend.event.domain.enums.EventStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record EventFilter(
        String text,
        Instant from,
        Instant to,
        UUID categoryId,
        UUID ownerId,
        UUID placeId,
        Set<EventStatus> statuses
) {
    public static EventFilter none() {
        return new EventFilter(null, null, null, null, null, null, null);
    }
}