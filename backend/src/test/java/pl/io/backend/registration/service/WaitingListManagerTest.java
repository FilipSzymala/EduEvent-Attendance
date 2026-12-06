package pl.io.backend.registration.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import pl.io.backend.registration.domain.Registration;
import pl.io.backend.registration.domain.RegistrationStatus;
import pl.io.backend.registration.exception.InvalidRegistrationStatusException;
import pl.io.backend.registration.repository.RegistrationRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WaitingListManagerTest {

    @Mock
    private RegistrationRepository registrationRepository;

    @InjectMocks
    private WaitingListManager waitingListManager;

    private Registration createRegistration(UUID id, UUID userId, UUID eventId, RegistrationStatus status, Instant createdAt) {
        Registration registration = new Registration(userId, eventId, status);
        ReflectionTestUtils.setField(registration, "id", id);
        ReflectionTestUtils.setField(registration, "createdAt", createdAt);
        return registration;
    }

    @Test
    @DisplayName("Should save new registration with WAITING_LIST status and UTC timestamp")
    void shouldAddParticipantToWaitingListWithUtcTimestamp() {
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        when(registrationRepository.save(any(Registration.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Registration result = waitingListManager.addToWaitingList(userId, eventId);

        ArgumentCaptor<Registration> captor = ArgumentCaptor.forClass(Registration.class);
        verify(registrationRepository).save(captor.capture());

        Registration saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo(userId);
        assertThat(saved.getEventId()).isEqualTo(eventId);
        assertThat(saved.getStatus()).isEqualTo(RegistrationStatus.WAITING_LIST);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(result).isSameAs(saved);
    }

    @Test
    @DisplayName("Should return current waiting list length for event")
    void shouldReturnWaitingListQueueLength() {
        UUID eventId = UUID.randomUUID();
        when(registrationRepository.countByEventIdAndStatus(eventId, RegistrationStatus.WAITING_LIST))
                .thenReturn(4L);

        int queueLength = waitingListManager.getQueueLength(eventId);

        assertThat(queueLength).isEqualTo(4);
        verify(registrationRepository).countByEventIdAndStatus(eventId, RegistrationStatus.WAITING_LIST);
    }

    @Test
    @DisplayName("Should assign queue positions strictly in FIFO order by createdAt and id tie-breaker")
    void shouldAssignPositionsInFifoOrderByCreatedAtAndIdTieBreaker() {
        UUID eventId = UUID.randomUUID();
        Instant earlier = Instant.parse("2026-12-05T10:00:00.000Z");
        Instant later = Instant.parse("2026-12-05T10:00:05.000Z");

        UUID firstId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID secondId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        UUID thirdId = UUID.fromString("00000000-0000-0000-0000-000000000003");

        Registration first = createRegistration(firstId, UUID.randomUUID(), eventId, RegistrationStatus.WAITING_LIST, earlier);
        Registration second = createRegistration(secondId, UUID.randomUUID(), eventId, RegistrationStatus.WAITING_LIST, later);
        Registration thirdSameTimeAsSecond = createRegistration(thirdId, UUID.randomUUID(), eventId, RegistrationStatus.WAITING_LIST, later);

        List<Registration> queueInMemory = List.of(thirdSameTimeAsSecond, first, second);

        when(registrationRepository.countPrecedingInQueue(eq(eventId), eq(RegistrationStatus.WAITING_LIST), any(Instant.class), any(UUID.class)))
                .thenAnswer(invocation -> {
                    Instant targetTime = invocation.getArgument(2);
                    UUID targetId = invocation.getArgument(3);
                    return queueInMemory.stream()
                            .filter(r -> r.getCreatedAt().isBefore(targetTime)
                                    || (r.getCreatedAt().equals(targetTime)
                                    && r.getId().toString().compareTo(targetId.toString()) < 0))
                            .count();
                });

        assertThat(waitingListManager.getQueuePosition(first)).isEqualTo(1);
        assertThat(waitingListManager.getQueuePosition(second)).isEqualTo(2);
        assertThat(waitingListManager.getQueuePosition(thirdSameTimeAsSecond)).isEqualTo(3);
    }

    @Test
    @DisplayName("Should throw InvalidRegistrationStatusException when checking queue position for non-waiting registration")
    void shouldThrowWhenCheckingPositionForNonWaitingRegistration() {
        UUID eventId = UUID.randomUUID();
        Registration mainListReg = createRegistration(UUID.randomUUID(), UUID.randomUUID(), eventId, RegistrationStatus.MAIN_LIST, Instant.now());
        Registration cancelledReg = createRegistration(UUID.randomUUID(), UUID.randomUUID(), eventId, RegistrationStatus.CANCELLED, Instant.now());

        assertThatThrownBy(() -> waitingListManager.getQueuePosition(mainListReg))
                .isInstanceOf(InvalidRegistrationStatusException.class);
        assertThatThrownBy(() -> waitingListManager.getQueuePosition(cancelledReg))
                .isInstanceOf(InvalidRegistrationStatusException.class);

        verifyNoInteractions(registrationRepository);
    }

    @Test
    @DisplayName("Should pop oldest waiting registration, promote it to MAIN_LIST, and save")
    void shouldPopAndPromoteOldestWaitingRegistration() {
        UUID eventId = UUID.randomUUID();
        Registration oldest = createRegistration(
                UUID.randomUUID(),
                UUID.randomUUID(),
                eventId,
                RegistrationStatus.WAITING_LIST,
                Instant.parse("2026-12-05T09:00:00Z")
        );

        when(registrationRepository.findFirstByEventIdAndStatusOrderByCreatedAtAscIdAsc(eventId, RegistrationStatus.WAITING_LIST))
                .thenReturn(Optional.of(oldest));
        when(registrationRepository.save(any(Registration.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Registration> promotedOpt = waitingListManager.popNextInQueue(eventId);

        assertThat(promotedOpt).isPresent();
        assertThat(promotedOpt.get().getStatus()).isEqualTo(RegistrationStatus.MAIN_LIST);
        assertThat(promotedOpt.get().getUserId()).isEqualTo(oldest.getUserId());
        verify(registrationRepository).save(oldest);
    }

    @Test
    @DisplayName("Should return empty Optional and not save when waiting list is empty")
    void shouldReturnEmptyWhenQueueIsEmpty() {
        UUID eventId = UUID.randomUUID();
        when(registrationRepository.findFirstByEventIdAndStatusOrderByCreatedAtAscIdAsc(eventId, RegistrationStatus.WAITING_LIST))
                .thenReturn(Optional.empty());

        Optional<Registration> result = waitingListManager.popNextInQueue(eventId);

        assertThat(result).isEmpty();
        verify(registrationRepository, never()).save(any());
    }
}
