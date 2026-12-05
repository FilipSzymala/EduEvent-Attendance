package pl.io.backend.attendance.adapter.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.io.backend.attendance.adapter.persistence.entity.ConfirmationAccessEntity;
import pl.io.backend.attendance.domain.AttendanceMethod;

public interface ConfirmationAccessRepository extends JpaRepository<ConfirmationAccessEntity, UUID> {
    @Query("select a.day.eventId from ConfirmationAccessEntity a where a.tokenHash = :hash")
    Optional<UUID> findEventIdByTokenHash(String hash);
    @EntityGraph(attributePaths = "day")
    Optional<ConfirmationAccessEntity> findByTokenHash(String tokenHash);
    List<ConfirmationAccessEntity> findByDay_IdAndRevokedFalse(UUID dayId);
    List<ConfirmationAccessEntity> findByDay_IdAndMethodAndRevokedFalse(UUID dayId, AttendanceMethod method);
}
