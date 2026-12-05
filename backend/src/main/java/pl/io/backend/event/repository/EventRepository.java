package pl.io.backend.event.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import pl.io.backend.event.domain.Event;
import pl.io.backend.event.domain.enums.EventStatus;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID>, JpaSpecificationExecutor<Event> {

    List<Event> findByOwnerIdOrderByStartDateAsc(UUID ownerId);
    List<Event> findByStatusInAndStartDateLessThanEqual(Collection<EventStatus> statuses, Instant now);
    List<Event> findByStatusAndEndDateLessThanEqual(EventStatus status, Instant now);
}