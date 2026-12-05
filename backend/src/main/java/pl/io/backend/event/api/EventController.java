package pl.io.backend.event.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.io.backend.event.api.dto.EventRequest;
import pl.io.backend.event.api.dto.StatusChangeRequest;
import pl.io.backend.event.domain.Event;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.service.EventData;
import pl.io.backend.event.service.EventQueryService;
import pl.io.backend.event.service.EventService;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final EventQueryService queryService;

    public EventController(EventService eventService, EventQueryService queryService) {
        this.eventService = eventService;
        this.queryService = queryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventInfo create(
            @RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
            @Valid @RequestBody EventRequest request) {
        Event event = eventService.createEvent(userId, request.toEventData());
        return queryService.getEventDetails(userId, event.getId());
    }

    @GetMapping
    public List<EventInfo> list(@RequestParam(required = false) String text,
                                @RequestParam(required = false) Instant from,
                                @RequestParam(required = false) Instant to,
                                @RequestParam(required = false) UUID categoryId,
                                @RequestParam(required = false) UUID ownerId,
                                @RequestParam(required = false) UUID placeId,
                                @RequestParam(required = false) Set<EventStatus> status) {
        return queryService.getEvents(new EventFilter(text, from, to, categoryId, ownerId, placeId, status));
    }

    @GetMapping("/mine")
    public List<EventInfo> mine(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId) {
        return queryService.getMyEvents(userId);
    }

    @GetMapping("/{id}")
    public EventInfo details(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                             @PathVariable UUID id) {
        return queryService.getEventDetails(userId, id);
    }

    @GetMapping("/{id}/duplicate")
    public EventData duplicate(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                               @PathVariable UUID id) {
        return eventService.duplicateEvent(userId, id);
    }

    @PostMapping("/drafts")
    @ResponseStatus(HttpStatus.CREATED)
    public EventInfo saveDraft(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                               @Valid @RequestBody EventRequest request) {
        Event event = eventService.saveDraft(userId, request.toEventData());
        return queryService.getEventDetails(userId, event.getId());
    }

    @PutMapping("/{id}")
    public EventInfo update(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                            @PathVariable UUID id, @Valid @RequestBody EventRequest request) {
        eventService.updateEvent(userId, id, request.toEventData());
        return queryService.getEventDetails(userId, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                       @PathVariable UUID id) {
        eventService.deleteEvent(userId, id);
    }

    @PostMapping("/{id}/publish")
    public EventInfo publish(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                             @PathVariable UUID id) {
        eventService.publishEvent(userId, id);
        return queryService.getEventDetails(userId, id);
    }

    @PatchMapping("/{id}/status")
    public EventInfo changeStatus(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                                  @PathVariable UUID id, @Valid @RequestBody StatusChangeRequest request) {
        eventService.changeStatus(userId, id, request.status());
        return queryService.getEventDetails(userId, id);
    }

    @PostMapping("/{id}/cancel")
    public EventInfo cancel(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                            @PathVariable UUID id) {
        eventService.cancelEvent(userId, id);
        return queryService.getEventDetails(userId, id);
    }

    @PostMapping("/{id}/archive")
    public EventInfo archive(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                             @PathVariable UUID id) {
        eventService.archiveEvent(userId, id);
        return queryService.getEventDetails(userId, id);
    }
}