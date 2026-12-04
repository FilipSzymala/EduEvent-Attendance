package pl.io.backend.attendance.adapter.persistence.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceDayEntity;

public interface AttendanceDayRepository extends JpaRepository<AttendanceDayEntity, UUID> {
    Optional<AttendanceDayEntity> findByEventIdAndDate(UUID eventId, LocalDate date);
    List<AttendanceDayEntity> findByEventIdOrderByDate(UUID eventId);
    @Query("select d from AttendanceDayEntity d where d.closesAt >= :from and d.closesAt < :to and d.closesAt <= :now order by d.eventId, d.date")
    List<AttendanceDayEntity> findClosed(Instant from, Instant to, Instant now);
}
