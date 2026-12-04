package pl.io.backend.reservation.adapter.internal;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;
import pl.io.backend.reservation.domain.Registration;
import pl.io.backend.reservation.domain.RegistrationStatus;
import pl.io.backend.reservation.dto.ParticipantRegistrationDto;
import pl.io.backend.reservation.repository.RegistrationRepository;

import java.util.List;
import java.util.UUID;

@Component
public class RegistrationQueryAdapter implements RegistrationQueryPort {
    private final RegistrationRepository registrationRepository;

    public RegistrationQueryAdapter(RegistrationRepository registrationRepository) {
        this.registrationRepository = registrationRepository;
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
}
