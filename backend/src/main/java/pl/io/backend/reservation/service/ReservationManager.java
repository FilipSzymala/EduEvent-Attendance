package pl.io.backend.reservation.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pl.io.backend.reservation.adapter.out.EventPort;
import pl.io.backend.reservation.domain.Reservation;
import pl.io.backend.reservation.domain.ReservationStatus;
import pl.io.backend.reservation.dto.ReservationResponse;
import pl.io.backend.reservation.exception.AlreadyRegisteredException;
import pl.io.backend.reservation.exception.EventNotFoundException;
import pl.io.backend.reservation.repository.ReservationRepository;

import java.util.List;
import java.util.UUID;

@Service
public class ReservationManager {
    private final ReservationRepository reservationRepository;
    private final EventPort eventPort;

    public ReservationManager(ReservationRepository reservationRepository, EventPort eventPort) {
        this.reservationRepository = reservationRepository;
        this.eventPort = eventPort;
    }

    private ReservationResponse mapToResponse(Reservation res) {
        Integer queuePos = null;
        if(res.getStatus() == ReservationStatus.WAITING) {
            long precedingCount = reservationRepository.countByEventIdAndStatusAndCreatedAtBefore(
                    res.getEventId(),
                    ReservationStatus.WAITING,
                    res.getCreatedAt()
            );

            queuePos = (int) (precedingCount + 1);
        }

        return new ReservationResponse(
                res.getId(),
                res.getUserId(),
                res.getEventId(),
                res.getStatus(),
                res.getCreatedAt(),
                queuePos
        );
    }

    @Transactional
    public ReservationResponse registerParticipant(UUID userId, UUID eventId) {
        if (!eventPort.existsAndIsOpen(eventId)) {
            throw new EventNotFoundException(eventId);
        }

        reservationRepository.findByEventIdAndUserId(eventId, userId)
                .ifPresent(existing -> {
                    if (existing.getStatus() != ReservationStatus.CANCELLED) {
                        throw new AlreadyRegisteredException(userId, eventId);
                    }
                });

        long confirmedCount = reservationRepository.countByEventIdAndStatus(eventId, ReservationStatus.CONFIRMED);
        int seatsLimit = eventPort.getSeatsLimit(eventId);

        ReservationStatus targetStatus = (confirmedCount < seatsLimit) ? ReservationStatus.CONFIRMED : ReservationStatus.WAITING;

        Reservation reservation = new Reservation(userId, eventId, targetStatus);
        Reservation saved = reservationRepository.save(reservation);

        return mapToResponse(saved);
    }

    @Transactional
    public List<ReservationResponse> getParticipantReservations(UUID userId) {
        return reservationRepository.findAllByUserId(userId).stream()
                .filter(res -> res.getStatus() != ReservationStatus.CANCELLED)
                .map(this::mapToResponse)
                .toList();
    }
}
