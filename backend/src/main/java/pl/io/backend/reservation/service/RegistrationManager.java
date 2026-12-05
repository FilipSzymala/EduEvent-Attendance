package pl.io.backend.reservation.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.reservation.adapter.external.CalendarPort;
import pl.io.backend.reservation.adapter.external.EventPort;
import pl.io.backend.reservation.adapter.external.NotificationPort;
import pl.io.backend.reservation.domain.Registration;
import pl.io.backend.reservation.domain.RegistrationStatus;
import pl.io.backend.reservation.dto.RegistrationResponse;
import pl.io.backend.reservation.exception.AlreadyRegisteredException;
import pl.io.backend.reservation.exception.EventNotAvailableException;
import pl.io.backend.reservation.exception.RegistrationNotFoundException;
import pl.io.backend.reservation.repository.RegistrationRepository;

import java.util.List;
import java.util.UUID;

@Service
public class RegistrationManager {
    private final RegistrationRepository registrationRepository;
    private final WaitingListManager waitingListManager;
    private final EventPort eventPort;
    private final CalendarPort calendarPort;
    private final NotificationPort notificationPort;

    private final Logger log = LoggerFactory.getLogger(RegistrationManager.class);

    public RegistrationManager(RegistrationRepository registrationRepository, WaitingListManager waitingListManager, EventPort eventPort, CalendarPort calendarPort, NotificationPort notificationPort) {
        this.registrationRepository = registrationRepository;
        this.waitingListManager = waitingListManager;
        this.eventPort = eventPort;
        this.calendarPort = calendarPort;
        this.notificationPort = notificationPort;
    }

    private RegistrationResponse mapToResponse(Registration reg) {
        Integer queuePos = null;
        if (reg.getStatus() == RegistrationStatus.WAITING_LIST) {
            queuePos = waitingListManager.getQueuePosition(reg);
        }

        return new RegistrationResponse(
                reg.getId(),
                reg.getUserId(),
                reg.getEventId(),
                reg.getStatus(),
                reg.getCreatedAt(),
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

        Registration saved;
        if (getAvailableSlotsCount(eventId) > 0) {
//            MAIN_LIST
            saved = registrationRepository.save(new Registration(userId, eventId, RegistrationStatus.MAIN_LIST));
            calendarPort.addScheduleEntry(userId, eventId);
        } else {
//            WAITING_LIST
            saved = waitingListManager.addToWaitingList(userId, eventId);
        }

        var response = mapToResponse(saved);

        if (saved.getStatus() == RegistrationStatus.MAIN_LIST){
            sendNotificationSafely(() -> notificationPort.sendMainListConfirmation(userId, eventId), "main list confirmation");
        } else {
            sendNotificationSafely(() -> notificationPort.sendWaitingListConfirmation(userId, eventId, response.queuePosition()), "waiting list confirmation");
        }

        return response;
    }

    @Transactional
    public List<RegistrationResponse> getParticipantRegistrations(UUID userId) {
        return registrationRepository.findAllByUserId(userId).stream()
                .filter(res -> res.getStatus() != RegistrationStatus.CANCELLED)
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public boolean cancelRegistration(UUID userId, UUID eventId) {
        var registration = registrationRepository.findActiveByEventAndUser(eventId, userId).orElseThrow(() -> new RegistrationNotFoundException("No active registration found for user %s and event %s".formatted(userId, eventId)));
        var prevStatus = registration.getStatus();

        registration.cancel();
        registrationRepository.save(registration);

        if (prevStatus == RegistrationStatus.MAIN_LIST) {
            calendarPort.removeScheduleEntry(userId, eventId);

            waitingListManager.popNextInQueue(eventId).ifPresent( promoted -> {
                calendarPort.addScheduleEntry(promoted.getUserId(), eventId);
                sendNotificationSafely(()-> notificationPort.sendPromotionNotification(promoted.getUserId(), eventId), "waiting list promotion");
            });
        }

        return true;
    }

    @Transactional(readOnly = true)
    public int getMainListCount(UUID eventId) {
        return (int) registrationRepository.countByEventIdAndStatus(eventId, RegistrationStatus.MAIN_LIST);
    }

    @Transactional(readOnly = true)
    public int getAvailableSlotsCount(UUID eventId) {
        int limit = eventPort.getParticipantLimit(eventId);
        return Math.max(0, limit - getMainListCount(eventId));
    }

    private void sendNotificationSafely(Runnable action, String context){
        try {
            action.run();
        } catch (Exception ex) {
            log.warn("Failed to send notification ({}), continuing without rollback", context, ex);
        }
    }
}
