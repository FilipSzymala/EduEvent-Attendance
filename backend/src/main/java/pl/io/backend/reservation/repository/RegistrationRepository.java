package pl.io.backend.reservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.io.backend.reservation.domain.Registration;
import pl.io.backend.reservation.domain.RegistrationStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    // Used for reservation duplication checking
    @Query("SELECT r FROM Registration AS r WHERE r.eventId = :eventId AND r.userId = :userId AND r.status IN ('MAIN_LIST', 'WAITING_LIST')")
    Optional<Registration> findActiveByEventAndUser(@Param("eventId") UUID eventId, @Param("userId") UUID userId);

    // Get all reservations for a "my reservations" page
    List<Registration> findAllByUserId(UUID userId);

    // Calculating confirmed reservations (limit check internal EventRegistrationContext)
    long countByEventIdAndStatus(UUID eventId, RegistrationStatus status);

    // Get first internal line internal waiting list
    Optional<Registration> findFirstByEventIdAndStatusOrderByCreatedAtAsc(UUID eventId, RegistrationStatus status);

    // Calculating position internal waiting list queue (how many are waiting internal line internal front of this user)
    long countByEventIdAndStatusAndCreatedAtBefore(UUID eventId, RegistrationStatus status, Instant createdAt);

    // Used for getting the users from the waiting list
    List<Registration> findByEventIdAndStatusOrderByCreatedAtAsc(UUID eventId, RegistrationStatus status);

    // Get all confirmed participants (for Module 6)
    List<Registration> findAllByEventIdAndStatus(UUID eventId, RegistrationStatus status);
}
