package pl.io.backend.calendar.services;

import org.springframework.stereotype.Service;
import pl.io.backend.calendar.dto.CalendarTileDto;
import pl.io.backend.calendar.dto.EventPreviewDto;
import pl.io.backend.calendar.exceptions.InvalidTimeRangeException;
import pl.io.backend.calendar.integration.EventModuleAdapter;
import pl.io.backend.calendar.integration.RegistrationCountProvider;
import pl.io.backend.calendar.mappers.EventMappers;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class CalendarService {
    private final EventModuleAdapter eventModuleAdapter;
    private final RegistrationCountProvider registrationCountProvider;

    public CalendarService(
            EventModuleAdapter eventModuleAdapter,
            RegistrationCountProvider registrationCountProvider
    ) {
        this.eventModuleAdapter = eventModuleAdapter;
        this.registrationCountProvider = registrationCountProvider;
    }

    public List<CalendarTileDto> getCalendarEvents(
            ZonedDateTime start,
            ZonedDateTime end,
            String text,
            UUID categoryId,
            UUID ownerId,
            UUID placeId,
            Set<EventStatus> statuses
    ) {
        validateTimeRange(start, end);

        final EventFilter filter = new EventFilter(
                text,
                start.toInstant(),
                end.toInstant(),
                categoryId,
                ownerId,
                placeId,
                statuses
        );

        return eventModuleAdapter.getEvents(filter)
                .stream()
                .map(eventInfo -> {
                    final int availableSeats = registrationCountProvider.calculateAvailableSeats(eventInfo);

                    return EventMappers.toCalendarTile(eventInfo, availableSeats);
                })
                .toList();
    }

    public EventPreviewDto getEventPreview(UUID eventId) {
        final EventInfo event = eventModuleAdapter.getEvent(eventId);
        final int availableSeats = registrationCountProvider.calculateAvailableSeats(event);

        return EventMappers.toEventPreviewDto(event, availableSeats);
    }


    private void validateTimeRange(ZonedDateTime start, ZonedDateTime end) {
        if (start == null || end == null) {
            throw new InvalidTimeRangeException("Daty początkowa i końcowa są wymagane");
        }
        if (!start.isBefore(end)) {
            throw new InvalidTimeRangeException("Data rozpoczęcia musi być wcześniejsza niż data zakończenia");
        }
    }
}