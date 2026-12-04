package pl.io.backend.event.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.event.domain.Event;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.integration.provided.EventProvider;
import pl.io.backend.event.integration.required.UserProvider;
import pl.io.backend.event.repository.EventRepository;
import pl.io.backend.event.repository.EventSpecifications;
import pl.io.backend.event.service.exception.EventAccessDeniedException;
import pl.io.backend.event.service.exception.EventNotFoundException;
import pl.io.backend.event.domain.EventAttachment;
import pl.io.backend.event.domain.EventAttachmentData;
import pl.io.backend.event.repository.EventAttachmentDataRepository;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class EventQueryService implements EventProvider {

    private final EventRepository eventRepository;
    private final UserProvider userProvider;
    private final EventAttachmentDataRepository attachmentDataRepository;

    public EventQueryService(EventRepository eventRepository, UserProvider userProvider,
                             EventAttachmentDataRepository attachmentDataRepository) {
        this.eventRepository = eventRepository;
        this.userProvider = userProvider;
        this.attachmentDataRepository = attachmentDataRepository;
    }

    @Override
    public EventInfo getEvent(UUID eventId) {
        Event event = findOrThrow(eventId);
        if (event.getStatus() == EventStatus.DRAFT) {
            throw new EventNotFoundException("Nie ma wydarzenia o id " + eventId);
        }
        return EventInfo.from(event);
    }

    @Override
    public List<EventInfo> getEvents(EventFilter filters) {
        EventFilter filter = filters == null ? EventFilter.none() : filters;
        return eventRepository
                .findAll(EventSpecifications.matching(filter), Sort.by("startDate"))
                .stream()
                .map(EventInfo::from)
                .toList();
    }

    public EventInfo getEventDetails(UUID userId, UUID eventId) {
        Event event = findOrThrow(eventId);
        if (event.getStatus() == EventStatus.DRAFT && !canManage(userId, event)) {
            throw new EventNotFoundException("Nie ma wydarzenia o id " + eventId);
        }
        return EventInfo.from(event);
    }

    public List<EventInfo> getMyEvents(UUID userId) {
        List<Event> events;
        if (userProvider.hasRole(userId, UserProvider.ADMIN)) {
            events = eventRepository.findAll(Sort.by("startDate"));
        } else if (userProvider.hasRole(userId, UserProvider.ORGANIZER)) {
            events = eventRepository.findByOwnerIdOrderByStartDateAsc(userId);
        } else {
            throw new EventAccessDeniedException("Tylko organizator lub administrator ma listę swoich wydarzeń");
        }
        return events.stream().map(EventInfo::from).toList();
    }

    private Event findOrThrow(UUID eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException("Nie ma wydarzenia o id " + eventId));
    }

    private boolean canManage(UUID userId, Event event) {
        if (userId == null) {
            return false;
        }
        return userProvider.hasRole(userId, UserProvider.ADMIN)
                || Objects.equals(event.getOwnerId(), userId);
    }

    public AttachmentFile getAttachmentFile(UUID userId, UUID eventId, UUID attachmentId) {
        Event event = findOrThrow(eventId);
        if (event.getStatus() == EventStatus.DRAFT && !canManage(userId, event)) {
            throw new EventNotFoundException("Nie ma wydarzenia o id " + eventId);
        }
        EventAttachment attachment = event.getAttachments().stream()
                .filter(a -> a.getId().equals(attachmentId))
                .findFirst()
                .orElseThrow(() -> new EventNotFoundException("Nie ma pliku o id " + attachmentId));
        EventAttachmentData data = attachmentDataRepository.findById(attachmentId)
                .orElseThrow(() -> new EventNotFoundException("Nie ma pliku o id " + attachmentId));
        return new AttachmentFile(attachment.getFileName(), attachment.getContentType(), data.getContent());
    }
}