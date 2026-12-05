package pl.io.backend.calendar.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.io.backend.calendar.dto.requests.TimeSlotRequestDto;
import pl.io.backend.calendar.dto.responses.ConflictResponseDto;
import pl.io.backend.calendar.exceptions.CalendarAccessDeniedException;
import pl.io.backend.calendar.exceptions.InvalidTimeRangeException;
import pl.io.backend.calendar.integration.EventModuleAdapter;
import pl.io.backend.calendar.integration.RegistrationCountProvider;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.users.api.AuthorizationProvider;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConflictValidatorServiceTest {

    @Mock
    private EventModuleAdapter eventModuleAdapter;

    @Mock
    private AuthorizationProvider authorizationProvider;

    private ConflictValidatorService conflictValidatorService;

    @BeforeEach
    void setUp() {
        RegistrationCountProvider registrationCountProvider = eventId -> 0;
        conflictValidatorService = new ConflictValidatorService(eventModuleAdapter, registrationCountProvider, authorizationProvider);
        lenient().when(
                authorizationProvider.hasRole("ORGANIZER")
        ).thenReturn(true);
    }

    @Test
    void checkAvailabilityDetectsOverlappingEvent() {
        UUID placeId = UUID.randomUUID();
        EventInfo existing = sampleEvent(
                placeId,
                Instant.parse("2026-06-15T08:00:00Z"), // 10:00–12:00 CEST
                Instant.parse("2026-06-15T10:00:00Z")
        );
        when(
                eventModuleAdapter.getEvents(any())
        ).thenReturn(List.of(existing));

        TimeSlotRequestDto request = new TimeSlotRequestDto(
                placeId,
                ZonedDateTime.parse("2026-06-15T11:00:00+02:00"),
                ZonedDateTime.parse("2026-06-15T13:00:00+02:00"),
                null
        );

        ConflictResponseDto response = conflictValidatorService.checkAvailability(request);

        assertThat(response.hasConflict()).isTrue();
        assertThat(response.conflictingEvents()).hasSize(1);
        assertThat(response.conflictingEvents().getFirst().eventId()).isEqualTo(existing.id());
    }

    @Test
    void checkAvailabilityDoesNotFlagTouchingIntervals() {
        UUID placeId = UUID.randomUUID();
        EventInfo existing = sampleEvent(
                placeId,
                Instant.parse("2026-06-15T08:00:00Z"), // 10:00–12:00 CEST
                Instant.parse("2026-06-15T10:00:00Z")
        );
        when(
                eventModuleAdapter.getEvents(any())
        ).thenReturn(List.of(existing));

        TimeSlotRequestDto request = new TimeSlotRequestDto(
                placeId,
                ZonedDateTime.parse("2026-06-15T12:00:00+02:00"),
                ZonedDateTime.parse("2026-06-15T14:00:00+02:00"),
                null
        );

        ConflictResponseDto response = conflictValidatorService.checkAvailability(request);

        assertThat(response.hasConflict()).isFalse();
        assertThat(response.conflictingEvents()).isEmpty();
    }

    @Test
    void checkAvailabilityExcludesEventWithMatchingExcludeId() {
        UUID placeId = UUID.randomUUID();
        EventInfo existing = sampleEvent(
                placeId,
                Instant.parse("2026-06-15T08:00:00Z"),
                Instant.parse("2026-06-15T10:00:00Z")
        );
        when(
                eventModuleAdapter.getEvents(any())
        ).thenReturn(List.of(existing));

        TimeSlotRequestDto request = new TimeSlotRequestDto(
                placeId,
                ZonedDateTime.parse("2026-06-15T10:00:00+02:00"),
                ZonedDateTime.parse("2026-06-15T12:00:00+02:00"),
                existing.id()
        );

        ConflictResponseDto response = conflictValidatorService.checkAvailability(request);

        assertThat(response.hasConflict()).isFalse();
        assertThat(response.conflictingEvents()).isEmpty();
    }

    @Test
    void checkAvailabilityQueriesOnlyBlockingStatuses() {
        UUID placeId = UUID.randomUUID();
        when(
                eventModuleAdapter.getEvents(any())
        ).thenReturn(List.of());

        TimeSlotRequestDto request = new TimeSlotRequestDto(
                placeId,
                ZonedDateTime.parse("2026-06-15T10:00:00+02:00"),
                ZonedDateTime.parse("2026-06-15T12:00:00+02:00"),
                null
        );

        conflictValidatorService.checkAvailability(request);

        ArgumentCaptor<EventFilter> captor = ArgumentCaptor.forClass(EventFilter.class);
        verify(eventModuleAdapter).getEvents(captor.capture());

        assertThat(captor.getValue().statuses())
                .doesNotContain(EventStatus.DRAFT, EventStatus.CANCELLED, EventStatus.ARCHIVED)
                .contains(EventStatus.PUBLISHED, EventStatus.REGISTRATION_OPEN, EventStatus.IN_PROGRESS);
    }

    @Test
    void checkAvailabilityThrowsWhenStartIsNotBeforeEnd() {
        TimeSlotRequestDto request = new TimeSlotRequestDto(
                UUID.randomUUID(),
                ZonedDateTime.parse("2026-06-15T12:00:00+02:00"),
                ZonedDateTime.parse("2026-06-15T12:00:00+02:00"),
                null
        );

        assertThatThrownBy(
                () -> conflictValidatorService.checkAvailability(request)
        ).isInstanceOf(InvalidTimeRangeException.class);
    }

    @Test
    void checkAvailabilityThrowsAccessDeniedWhenUserIsNotOrganizer() {
        when(authorizationProvider.hasRole("ORGANIZER")).thenReturn(false);

        TimeSlotRequestDto request = new TimeSlotRequestDto(
                UUID.randomUUID(),
                ZonedDateTime.parse("2026-06-15T10:00:00+02:00"),
                ZonedDateTime.parse("2026-06-15T12:00:00+02:00"),
                null
        );

        assertThatThrownBy(
                () -> conflictValidatorService.checkAvailability(request)
        ).isInstanceOf(CalendarAccessDeniedException.class);
    }

    private EventInfo sampleEvent(UUID placeId, Instant start, Instant end) {
        return new EventInfo(
                UUID.randomUUID(),
                "Istniejące wydarzenie",
                "Opis",
                "Agenda",
                50,
                start,
                end,
                UUID.randomUUID(),
                EventStatus.PUBLISHED,
                placeId,
                "Aula F10",
                "ul. Wólczańska 215",
                Set.of(),
                List.of(),
                List.of()
        );
    }
}