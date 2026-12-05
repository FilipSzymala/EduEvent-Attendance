package pl.io.backend.attendance.adapter.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceRecordEntity;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecordEntity, UUID> {
    Optional<AttendanceRecordEntity> findByDay_IdAndUserId(UUID dayId, UUID userId);
    List<AttendanceRecordEntity> findByDay_Id(UUID dayId);
    @EntityGraph(attributePaths = "tags")
    @Query("select r from AttendanceRecordEntity r where r.day.id = :dayId")
    List<AttendanceRecordEntity> findWithTags(UUID dayId);
    @EntityGraph(attributePaths = "tags")
    @Query("select r from AttendanceRecordEntity r join r.tags t where t.id = :tagId")
    List<AttendanceRecordEntity> findUsingTag(UUID tagId);
}
