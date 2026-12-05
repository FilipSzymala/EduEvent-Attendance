package pl.io.backend.attendance.adapter.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceTagEntity;

public interface AttendanceTagRepository extends JpaRepository<AttendanceTagEntity, UUID> {
    Optional<AttendanceTagEntity> findByEventIdAndName(UUID eventId, String name);
    Optional<AttendanceTagEntity> findByIdAndEventId(UUID id, UUID eventId);
    List<AttendanceTagEntity> findByEventIdOrderByName(UUID eventId);
}
