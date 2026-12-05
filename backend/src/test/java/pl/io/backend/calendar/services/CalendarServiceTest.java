package pl.io.backend.calendar.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.io.backend.calendar.config.CalendarConfig;
import pl.io.backend.calendar.dto.CalendarTileDto;
import pl.io.backend.calendar.dto.EventPreviewDto;
import pl.io.backend.calendar.exceptions.CalendarEventNotFoundException;
import pl.io.backend.calendar.exceptions.InvalidTimeRangeException;
import pl.io.backend.calendar.integration.EventModuleAdapter;
import pl.io.backend.calendar.integration.RegistrationCountProvider;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalendarServiceTest {

    @Mock
    private EventModuleAdapter eventModuleAdapter;

    private CalendarService calendarService;
    private int registeredCount;

    @BeforeEach
    void setUp() {
        registeredCount = 0;
        RegistrationCountProvider registrationCountProvider = eventId -> registeredCount;
        calendarService = new CalendarService(eventModuleAdapter, registrationCountProvider);
    }

    @Test
    void getCalendarEventsConvertsSummerAndWinterTimesToPolandZone() {
        EventInfo summerEvent = sampleEvent(
                "Letni wykład",
                50,
                Instant.parse("2026-07-10T08:00:00Z"), // 10:00 CEST (+02:00)
                Instant.parse("2026-07-10T10:00:00Z")
        );
        EventInfo winterEvent = sampleEvent(
                "Zimowy wykład",
                30,
                Instant.parse("2026-01-10T08:00:00Z"), // 09:00 CET (+01:00)
                Instant.parse("2026-01-10T10:00:00Z")
        );

        when(
                eventModuleAdapter.getEvents(any())
        ).thenReturn(List.of(summerEvent, winterEvent));

        ZonedDateTime start = ZonedDateTime.parse("2026-01-01T00:00:00+01:00");
        ZonedDateTime end = ZonedDateTime.parse("2026-12-31T23:59:59+01:00");

        List<CalendarTileDto> tiles = calendarService.getCalendarEvents(
                start,
                end,
                null,
                null,
                null,
                null,
                null
        );

        assertThat(tiles).hasSize(2);
        assertThat(tiles.get(0).startDate().getZone()).isEqualTo(CalendarConfig.POLAND_ZONE);
        assertThat(tiles.get(0).startDate().getHour()).isEqualTo(10);
        assertThat(tiles.get(1).startDate().getZone()).isEqualTo(CalendarConfig.POLAND_ZONE);
        assertThat(tiles.get(1).startDate().getHour()).isEqualTo(9);
    }

    @Test
    void getCalendarEventsCalculatesAvailableSeatsAndClampsToZero() {
        registeredCount = 60; // więcej zapisanych niż limit -> powinno zwrócić 0
        EventInfo fullEvent = sampleEvent(
                "Pełne wydarzenie",
                50,
                Instant.parse("2026-06-15T08:00:00Z"),
                Instant.parse("2026-06-15T10:00:00Z")
        );
        when(eventModuleAdapter.getEvents(any())).thenReturn(List.of(fullEvent));

        List<CalendarTileDto> tiles = calendarService.getCalendarEvents(
                ZonedDateTime.parse("2026-06-15T00:00:00+02:00"),
                ZonedDateTime.parse("2026-06-16T00:00:00+02:00"),
                null, null, null, null, null
        );

        assertThat(tiles).hasSize(1);
        assertThat(tiles.getFirst().availableSeats()).isZero();
    }

    @Test
    void getCalendarEventsForwardsAllFiltersToEventModule() {
        UUID categoryId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID placeId = UUID.randomUUID();
        Set<EventStatus> statuses = Set.of(EventStatus.PUBLISHED);
        ZonedDateTime start = ZonedDateTime.parse("2026-06-15T08:00:00+02:00");
        ZonedDateTime end = ZonedDateTime.parse("2026-06-15T18:00:00+02:00");

        when(eventModuleAdapter.getEvents(any())).thenReturn(List.of());

        calendarService.getCalendarEvents(start, end, "Java", categoryId, ownerId, placeId, statuses);

        ArgumentCaptor<EventFilter> captor = ArgumentCaptor.forClass(EventFilter.class);
        verify(eventModuleAdapter).getEvents(captor.capture());

        EventFilter sent = captor.getValue();
        assertThat(sent.text()).isEqualTo("Java");
        assertThat(sent.from()).isEqualTo(start.toInstant());
        assertThat(sent.to()).isEqualTo(end.toInstant());
        assertThat(sent.categoryId()).isEqualTo(categoryId);
        assertThat(sent.ownerId()).isEqualTo(ownerId);
        assertThat(sent.placeId()).isEqualTo(placeId);
        assertThat(sent.statuses()).isEqualTo(statuses);
    }

    @Test
    void getCalendarEventsThrowsWhenTimeRangeIsInvalid() {
        ZonedDateTime t1 = ZonedDateTime.parse("2026-06-15T12:00:00+02:00");
        ZonedDateTime t2 = ZonedDateTime.parse("2026-06-15T10:00:00+02:00");

        assertThatThrownBy(
                () -> calendarService.getCalendarEvents(
                        null,
                        t1,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        ).isInstanceOf(InvalidTimeRangeException.class);

        assertThatThrownBy(
                () -> calendarService.getCalendarEvents(
                        t1,
                        t1,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        ).isInstanceOf(InvalidTimeRangeException.class);

        assertThatThrownBy(
                () -> calendarService.getCalendarEvents(
                        t1,
                        t2,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        ).isInstanceOf(InvalidTimeRangeException.class);
    }

    @Test
    void getEventPreviewReturnsMappedDetailsWithRemainingSeats() {
        registeredCount = 12;
        EventInfo event = sampleEvent(
                "Seminarium AI",
                40,
                Instant.parse("2026-06-15T08:00:00Z"),
                Instant.parse("2026-06-15T10:00:00Z")
        );
        when(eventModuleAdapter.getEvent(event.id())).thenReturn(event);

        EventPreviewDto preview = calendarService.getEventPreview(event.id());

        assertThat(preview.eventId()).isEqualTo(event.id());
        assertThat(preview.limit()).isEqualTo(40);
        assertThat(preview.availableSeats()).isEqualTo(28);
        assertThat(preview.detailsUrl()).isEqualTo("/api/events/" + event.id());
        assertThat(preview.startDate().getZone()).isEqualTo(CalendarConfig.POLAND_ZONE);
    }

    @Test
    void getEventPreviewPropagatesNotFoundException() {
        UUID missingId = UUID.randomUUID();
        when(eventModuleAdapter.getEvent(missingId)).thenThrow(new CalendarEventNotFoundException(missingId));

        assertThatThrownBy(
                () -> calendarService.getEventPreview(missingId)
        ).isInstanceOf(CalendarEventNotFoundException.class);
    }

    private EventInfo sampleEvent(String name, int limit, Instant start, Instant end) {
        return new EventInfo(
                UUID.randomUUID(),
                name,
                "Opis wydarzenia",
                "Agenda",
                limit,
                start,
                end,
                UUID.randomUUID(),
                EventStatus.PUBLISHED,
                UUID.randomUUID(),
                "Aula F10",
                "ul. Wólczańska 215",
                Set.of(),
                List.of(),
                List.of()
        );
    }
}