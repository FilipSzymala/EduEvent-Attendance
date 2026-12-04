package pl.io.backend.reservation.adapter.out;

import java.util.UUID;

public interface CalendarPort {
    void addScheduleEntry(UUID userId, UUID eventId);

    void removeScheduleEntry(UUID userId, UUID eventId);
}
