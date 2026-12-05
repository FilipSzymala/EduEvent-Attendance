package pl.io.backend.calendar.api;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.io.backend.calendar.dto.CalendarTileDto;
import pl.io.backend.calendar.dto.EventPreviewDto;
import pl.io.backend.calendar.dto.requests.TimeSlotRequestDto;
import pl.io.backend.calendar.dto.responses.ConflictResponseDto;
import pl.io.backend.calendar.services.CalendarService;
import pl.io.backend.calendar.services.ConflictValidatorService;
import pl.io.backend.event.domain.enums.EventStatus;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    private final CalendarService calendarService;
    private final ConflictValidatorService conflictValidatorService;

    public CalendarController(
            CalendarService calendarService,
            ConflictValidatorService conflictValidatorService
    ) {
        this.calendarService = calendarService;
        this.conflictValidatorService = conflictValidatorService;
    }

    @GetMapping("/events")
    public List<CalendarTileDto> getCalendarEvents(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) ZonedDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) ZonedDateTime end,
            @RequestParam(required = false) String text,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID ownerId,
            @RequestParam(required = false) UUID placeId,
            @RequestParam(required = false) Set<EventStatus> statuses
    ) {
        return calendarService.getCalendarEvents(start, end, text, categoryId, ownerId, placeId, statuses);
    }

    @GetMapping("/events/{eventId}/preview")
    public EventPreviewDto getEventPreview(@PathVariable UUID eventId) {
        return calendarService.getEventPreview(eventId);
    }

    @PostMapping("/event-availability")
    public ConflictResponseDto checkAvailability(@Valid @RequestBody TimeSlotRequestDto request) {
        return conflictValidatorService.checkAvailability(request);
    }
}