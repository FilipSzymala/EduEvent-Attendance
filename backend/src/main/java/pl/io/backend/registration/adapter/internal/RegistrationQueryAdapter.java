package pl.io.backend.registration.adapter.internal;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.registration.adapter.external.EventPort;
import pl.io.backend.registration.domain.Registration;
import pl.io.backend.registration.domain.RegistrationStatus;
import pl.io.backend.registration.dto.EventOccupancyStats;
import pl.io.backend.registration.dto.ParticipantRegistrationDto;
import pl.io.backend.registration.repository.RegistrationRepository;
import pl.io.backend.registration.service.RegistrationManager;
import pl.io.backend.registration.service.WaitingListManager;

import java.util.List;
import java.util.UUID;

@Component
public class RegistrationQueryAdapter implements RegistrationQueryPort {
    private final RegistrationRepository registrationRepository;
    private final WaitingListManager waitingListManager;
    private final RegistrationManager registrationManager;
    private final EventPort eventPort;

    public RegistrationQueryAdapter(RegistrationRepository registrationRepository, WaitingListManager waitingListManager, RegistrationManager registrationManager, EventPort eventPort) {
        this.registrationRepository = registrationRepository;
        this.waitingListManager = waitingListManager;
        this.registrationManager = registrationManager;
        this.eventPort = eventPort;
    }

    @Override
    @Transactional
    public List<UUID> getMainListUserIds(UUID eventId) {
        return registrationRepository.findAllByEventIdAndStatus(eventId, RegistrationStatus.MAIN_LIST)
                .stream()
                .map(Registration::getUserId)
                .toList();
    }

    @Override
    @Transactional
    public boolean isUserOnMainList(UUID eventId, UUID userId) {
        return registrationRepository.findActiveByEventAndUser(eventId, userId)
                .map(reg -> reg.getStatus() == RegistrationStatus.MAIN_LIST)
                .orElse(false);
    }

    @Override
    @Transactional
    public List<ParticipantRegistrationDto> getUserActiveRegistrations(UUID userId) {
        return registrationRepository.findAllByUserId(userId).stream()
                .filter(reg -> reg.getStatus() != RegistrationStatus.CANCELLED)
                .map(reg -> new ParticipantRegistrationDto(
                        reg.getUserId(),
                        reg.getEventId(),
                        reg.getStatus(),
                        reg.getCreatedAt()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EventOccupancyStats getOccupancyStats(UUID eventId) {
        int limit = eventPort.getParticipantLimit(eventId);
        int mainListCount = registrationManager.getMainListCount(eventId);
        int availableSlots = registrationManager.getAvailableSlotsCount(eventId);
        int waitingListLength = waitingListManager.getQueueLength(eventId);

        return new EventOccupancyStats(eventId, limit, mainListCount, availableSlots, waitingListLength);
    }
}
