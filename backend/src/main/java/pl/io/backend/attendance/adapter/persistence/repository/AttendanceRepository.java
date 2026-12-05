package pl.io.backend.attendance.adapter.persistence.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceEntity;

public interface AttendanceRepository extends JpaRepository<AttendanceEntity, UUID> {
    Optional<AttendanceEntity> findByEventId(UUID eventId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AttendanceEntity a where a.eventId = :eventId")
    Optional<AttendanceEntity> lockByEventId(UUID eventId);
}
