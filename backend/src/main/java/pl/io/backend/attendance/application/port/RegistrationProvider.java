package pl.io.backend.attendance.application.port;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import pl.io.backend.attendance.application.port.model.Participant;

public interface RegistrationProvider {
    List<Participant> mainList(UUID eventId);
    // Eligibility for a specific event day, including people without attendance records.
    List<Participant> historicalMainList(UUID eventId, LocalDate date);
    List<UUID> historicalEventIds(UUID userId);
}
