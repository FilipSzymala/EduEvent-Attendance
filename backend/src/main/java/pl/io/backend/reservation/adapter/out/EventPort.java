package pl.io.backend.reservation.adapter.out;

import java.util.UUID;

public interface EventPort {
    int getSeatsLimit(UUID eventId);
    boolean existsAndIsOpen(UUID eventId);
}
