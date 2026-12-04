package pl.io.backend.reservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.io.backend.reservation.domain.Reservation;
import pl.io.backend.reservation.domain.ReservationStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // Used for reservation duplication checking
    Optional<Reservation> findByEventIdAndUserId(UUID eventId, UUID userId);

    // Get all reservations for a "my reservations" page
    List<Reservation> findAllByUserId(UUID userId);

    // Calculating confirmed reservations (limit check in EventRegistrationContext)
    long countByEventIdAndStatus(UUID eventId, ReservationStatus status);

    // Get first in line in waiting list
    Optional<Reservation> findFirstByEventIdAndStatusOrderByCreatedAtAsc(UUID eventId, ReservationStatus status);

    // Calculating position in waiting list queue (how many are waiting in line in front of this user)
    long countByEventIdAndStatusAndCreatedAtBefore(UUID eventId, ReservationStatus status, Instant createdAt);

    // Used for getting the users from the waiting list
    List<Reservation> findByEventIdAndStatusOrderByCreatedAtAsc(UUID eventId, ReservationStatus status);

    // Get all confirmed participants (for Module 6)
    List<Reservation> findAllByEventIdAndStatus(UUID eventId, ReservationStatus status);
}
