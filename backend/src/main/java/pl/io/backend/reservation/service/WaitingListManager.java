package pl.io.backend.reservation.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.reservation.domain.Registration;
import pl.io.backend.reservation.domain.RegistrationStatus;
import pl.io.backend.reservation.exception.InvalidRegistrationStatusException;
import pl.io.backend.reservation.repository.RegistrationRepository;

import java.util.Optional;
import java.util.UUID;

@Service
public class WaitingListManager {
    private final RegistrationRepository repo;

    public WaitingListManager(RegistrationRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Registration addToWaitingList(UUID userId, UUID eventId) {
        return repo.save(new Registration(userId, eventId, RegistrationStatus.WAITING_LIST));
    }

    @Transactional(readOnly = true)
    public int getQueueLength(UUID eventId) {
        return (int) repo.countByEventIdAndStatus(eventId, RegistrationStatus.WAITING_LIST);
    }

//    TODO: getWaitingList here instead of in registrationamanager

    @Transactional(readOnly = true)
    public int getQueuePosition(Registration registration) {
        if (registration.getStatus()!=RegistrationStatus.WAITING_LIST) {
            throw new InvalidRegistrationStatusException("Registration #%s is not on the waiting list (status: %s)".formatted(registration.getId(), registration.getStatus()));
        }

        long precedingCount = repo.countPrecedingInQueue(registration.getEventId(), RegistrationStatus.WAITING_LIST, registration.getCreatedAt(), registration.getId());
        return (int) precedingCount + 1;
    }

    @Transactional
    public Optional<Registration> popNextInQueue(UUID eventId){
        return repo.findFirstByEventIdAndStatusOrderByCreatedAtAscIdAsc(eventId, RegistrationStatus.WAITING_LIST).map(next -> {
            next.promoteToMainList();
            return repo.save(next);
        });
    }
}
