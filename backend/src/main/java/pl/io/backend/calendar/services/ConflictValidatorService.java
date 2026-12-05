package pl.io.backend.calendar.services;

import org.springframework.stereotype.Service;
import pl.io.backend.calendar.dto.CalendarTileDto;
import pl.io.backend.calendar.dto.responses.ConflictResponseDto;
import pl.io.backend.calendar.dto.requests.TimeSlotRequestDto;
import pl.io.backend.calendar.exceptions.CalendarAccessDeniedException;
import pl.io.backend.calendar.exceptions.InvalidTimeRangeException;
import pl.io.backend.calendar.integration.EventModuleAdapter;
import pl.io.backend.calendar.integration.RegistrationCountProvider;
import pl.io.backend.calendar.mappers.EventMappers;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.users.api.AuthorizationProvider;

import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class ConflictValidatorService {

    private static final Set<EventStatus> BLOCKING_STATUSES = EnumSet.of(
            EventStatus.PUBLISHED,
            EventStatus.REGISTRATION_OPEN,
            EventStatus.REGISTRATION_CLOSED,
            EventStatus.IN_PROGRESS,
            EventStatus.ENDED
    );

    private final EventModuleAdapter eventModuleAdapter;
    private final RegistrationCountProvider registrationCountProvider;
    private final AuthorizationProvider authorizationProvider;

    public ConflictValidatorService(
            EventModuleAdapter eventModuleAdapter,
            RegistrationCountProvider registrationCountProvider,
            AuthorizationProvider authorizationProvider
    ) {
        this.eventModuleAdapter = eventModuleAdapter;
        this.registrationCountProvider = registrationCountProvider;
        this.authorizationProvider = authorizationProvider;
    }

    public ConflictResponseDto checkAvailability(TimeSlotRequestDto request) {
        if (!authorizationProvider.hasRole("ORGANIZER")) {
            throw new CalendarAccessDeniedException(
                    "Tylko organizator może sprawdzać dostępność terminów i lokalizacji"
            );
        }

        if (!request.startDate().isBefore(request.endDate())) {
            throw new InvalidTimeRangeException("Data rozpoczęcia musi być wcześniejsza niż data zakończenia");
        }

        final Instant reqStart = request.startDate().toInstant();
        final Instant reqEnd = request.endDate().toInstant();
        final EventFilter filter = new EventFilter(
                null,
                reqStart,
                reqEnd,
                null,
                null,
                request.placeId(),
                BLOCKING_STATUSES
        );

        List<CalendarTileDto> conflicts = eventModuleAdapter.getEvents(filter)
                .stream()
                .filter(
                        event -> !Objects.equals(event.id(), request.excludeEventId())
                )
                .filter(event -> overlaps(reqStart, reqEnd, event))
                .map(eventInfo -> EventMappers.toCalendarTile(
                        eventInfo,
                        registrationCountProvider.calculateAvailableSeats(eventInfo)
                ))
                .toList();

        return new ConflictResponseDto(!conflicts.isEmpty(), conflicts);
    }

    private boolean overlaps(Instant reqStart, Instant reqEnd, EventInfo existing) {
        return reqStart.isBefore(existing.endDate()) && reqEnd.isAfter(existing.startDate());
    }
}