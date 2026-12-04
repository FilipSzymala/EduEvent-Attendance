package pl.io.backend.reservation.adapter.out;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EventMockAdapter implements EventPort {
    @Override
    public int getSeatsLimit(UUID eventId) {
        return 50;
    }

    @Override
    public boolean existsAndIsOpen(UUID eventId) {
        return true;
    }
}
