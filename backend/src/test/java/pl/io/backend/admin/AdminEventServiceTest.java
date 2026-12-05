package pl.io.backend.admin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.io.backend.admin.services.AdminEventService;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.service.EventQueryService;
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
class AdminEventServiceTest {

    @Mock
    private EventQueryService eventFacade;

    @InjectMocks
    private AdminEventService service;

    private EventInfo createEvent(UUID id, String name, EventStatus status) {
        return new EventInfo(
                id,
                name,
                "Opis wydarzenia",
                "Agenda",
                100,
                Instant.now(),
                Instant.now().plusSeconds(3600),
                UUID.randomUUID(),
                status,
                null,
                null,
                null,
                Set.of(),
                List.of(),
                List.of()
        );
    }

    @Test
    void returnsAllEvents() {
        List<EventInfo> events = List.of(
                createEvent(UUID.randomUUID(), "Konferencja Java", EventStatus.PUBLISHED),
                createEvent(UUID.randomUUID(), "Warsztaty Spring", EventStatus.REGISTRATION_OPEN)
        );
        when(eventFacade.getEvents(null)).thenReturn(events);

        List<EventInfo> result = service.getEvents();

        assertThat(result).containsExactlyElementsOf(events);
        verify(eventFacade).getEvents(null);
    }

    @Test
    void returnsEmptyListWhenNoEventsExist() {
        when(eventFacade.getEvents(null)).thenReturn(List.of());

        List<EventInfo> result = service.getEvents();

        assertThat(result).isEmpty();
        verify(eventFacade).getEvents(null);
    }

    @Test
    void returnsEventById() {
        UUID id = UUID.randomUUID();
        EventInfo event = createEvent(id, "Konferencja Java", EventStatus.PUBLISHED);
        when(eventFacade.getEvent(id)).thenReturn(event);

        EventInfo result = service.getEventById(id);

        assertThat(result).isSameAs(event);
        verify(eventFacade).getEvent(id);
    }

    @Test
    void throwsExceptionWhenEventDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(eventFacade.getEvent(id)).thenThrow(new EventNotFoundException("Nie ma wydarzenia o id " + id));

        assertThatThrownBy(() -> service.getEventById(id))
                .isInstanceOf(EventNotFoundException.class);
        verify(eventFacade).getEvent(id);
    }
}
