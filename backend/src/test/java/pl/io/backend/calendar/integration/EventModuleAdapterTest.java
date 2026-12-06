package pl.io.backend.calendar.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.io.backend.calendar.exceptions.CalendarEventNotFoundException;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.integration.provided.EventProvider;
import pl.io.backend.event.service.exception.EventNotFoundException;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventModuleAdapterTest {

    @Mock
    private EventProvider eventProvider;

    @InjectMocks
    private EventModuleAdapter eventModuleAdapter;

    @Test
    void getEventsDelegatesToEventProvider() {
        EventFilter filter = EventFilter.none();
        EventInfo event = sampleEvent(UUID.randomUUID());
        when(
                eventProvider.getEvents(filter)
        ).thenReturn(List.of(event));

        List<EventInfo> result = eventModuleAdapter.getEvents(filter);

        assertThat(result).containsExactly(event);
        verify(eventProvider).getEvents(filter);
    }

    @Test
    void getEventReturnsEventWhenFound() {
        UUID eventId = UUID.randomUUID();
        EventInfo event = sampleEvent(eventId);
        when(
                eventProvider.getEvent(eventId)
        ).thenReturn(event);

        EventInfo result = eventModuleAdapter.getEvent(eventId);

        assertThat(result).isEqualTo(event);
    }

    @Test
    void getEventTranslatesEventNotFoundExceptionToCalendarEventNotFoundException() {
        UUID missingId = UUID.randomUUID();
        when(
                eventProvider.getEvent(missingId)
        ).thenThrow(new EventNotFoundException("Brak wydarzenia"));

        assertThatThrownBy(
                () -> eventModuleAdapter.getEvent(missingId)
        )
                .isInstanceOf(CalendarEventNotFoundException.class)
                .hasMessageContaining(missingId.toString());
    }

    private EventInfo sampleEvent(UUID id) {
        return new EventInfo(
                id,
                "Seminarium",
                "Opis",
                "Agenda",
                30,
                Instant.parse("2026-06-15T08:00:00Z"),
                Instant.parse("2026-06-15T10:00:00Z"),
                UUID.randomUUID(),
                EventStatus.PUBLISHED,
                UUID.randomUUID(),
                "Sala 101",
                "ul. Akademicka 2",
                Set.of(),
                List.of(),
                List.of()
        );
    }
}