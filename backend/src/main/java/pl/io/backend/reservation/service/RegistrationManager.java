package pl.io.backend.reservation.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pl.io.backend.reservation.adapter.out.CalendarMockAdapter;
import pl.io.backend.reservation.adapter.out.CalendarPort;
import pl.io.backend.reservation.adapter.out.EventPort;
import pl.io.backend.reservation.domain.Registration;
import pl.io.backend.reservation.domain.RegistrationStatus;
import pl.io.backend.reservation.dto.RegistrationResponse;
import pl.io.backend.reservation.exception.AlreadyRegisteredException;
import pl.io.backend.reservation.exception.EventNotAvailableException;
import pl.io.backend.reservation.repository.RegistrationRepository;

import java.util.List;
import java.util.UUID;

@Service
public class RegistrationManager {
    private final RegistrationRepository registrationRepository;
    private final EventPort eventPort;
    private final CalendarPort calendarPort;

    public RegistrationManager(RegistrationRepository registrationRepository, EventPort eventPort, CalendarPort calendarPort) {
        this.registrationRepository = registrationRepository;
        this.eventPort = eventPort;
        this.calendarPort = calendarPort;
    }

    private RegistrationResponse mapToResponse(Registration res) {
        Integer queuePos = null;
        if(res.getStatus() == RegistrationStatus.WAITING_LIST) {
            long precedingCount = registrationRepository.countByEventIdAndStatusAndCreatedAtBefore(
                    res.getEventId(),
                    RegistrationStatus.WAITING_LIST,
                    res.getCreatedAt()
            );

            queuePos = (int) (precedingCount + 1);
        }

        return new RegistrationResponse(
                res.getId(),
                res.getUserId(),
                res.getEventId(),
                res.getStatus(),
                res.getCreatedAt(),
                queuePos
        );
    }

    @Transactional
    public RegistrationResponse registerParticipant(UUID userId, UUID eventId) {
        if (!eventPort.isRegistrationOpen(eventId)) {
            throw new EventNotAvailableException(eventId);
        }

        registrationRepository.findActiveByEventAndUser(eventId, userId)
                .ifPresent(existing -> {
                    if (existing.getStatus() != RegistrationStatus.CANCELLED) {
                        throw new AlreadyRegisteredException(userId, eventId);
                    }
                });

        long confirmedCount = registrationRepository.countByEventIdAndStatus(eventId, RegistrationStatus.MAIN_LIST);
        int seatsLimit = eventPort.getParticipantLimit(eventId);

        RegistrationStatus targetStatus = (confirmedCount < seatsLimit) ? RegistrationStatus.MAIN_LIST : RegistrationStatus.WAITING_LIST;

        Registration reservation = new Registration(userId, eventId, targetStatus);
        Registration saved = registrationRepository.save(reservation);

        if (saved.getStatus() == RegistrationStatus.MAIN_LIST) {
            calendarPort.addScheduleEntry(userId, eventId);
        }

        return mapToResponse(saved);
    }

    @Transactional
    public List<RegistrationResponse> getParticipantRegistrations(UUID userId) {
        return registrationRepository.findAllByUserId(userId).stream()
                .filter(res -> res.getStatus() != RegistrationStatus.CANCELLED)
                .map(this::mapToResponse)
                .toList();
    }
}
