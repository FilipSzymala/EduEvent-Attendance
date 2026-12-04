package pl.io.backend.attendance.application.port;

import java.util.UUID;
import pl.io.backend.attendance.application.port.model.Event;

public interface EventProvider {
    Event get(UUID eventId);
}
