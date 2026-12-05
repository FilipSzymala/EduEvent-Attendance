package pl.io.backend.registration.adapter.external;

import java.util.UUID;

public interface CalendarPort {
    void addScheduleEntry(UUID userId, UUID eventId);

    void removeScheduleEntry(UUID userId, UUID eventId);
}
