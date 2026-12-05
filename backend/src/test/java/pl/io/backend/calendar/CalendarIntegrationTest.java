package pl.io.backend.calendar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.event.domain.Event;
import pl.io.backend.event.domain.Place;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.repository.EventRepository;
import pl.io.backend.event.repository.PlaceRepository;
import pl.io.backend.users.services.AuthorizationService;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CalendarIntegrationTest {

    private static final UUID ORGANIZER_ID = UUID.randomUUID();
    private static final UUID CATEGORY_IT = UUID.randomUUID();
    private static final UUID CATEGORY_MATH = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @MockitoBean
    private AuthorizationService authorizationService;

    private Place aulaF10;
    private Place salaB20;
    private Event publishedEvent;
    private Event draftEvent;
    private Event cancelledEvent;

    @BeforeEach
    void setUp() {
        when(authorizationService.hasRole("ORGANIZER")).thenReturn(true);

        aulaF10 = placeRepository.save(new Place("Aula F10", "Duża aula", "ul. Wólczańska 215"));
        salaB20 = placeRepository.save(new Place("Sala B20", "Laboratorium", "ul. Piotrkowska 10"));

        // 2026-06-15 10:00–12:00 czasu polskiego (CEST = UTC+2 -> 08:00–10:00Z)
        publishedEvent = new Event(
                "Warsztaty Spring Boot",
                50,
                Instant.parse("2026-06-15T08:00:00Z"),
                Instant.parse("2026-06-15T10:00:00Z"),
                ORGANIZER_ID,
                EventStatus.PUBLISHED
        );
        publishedEvent.setDescription("Praktyczne warsztaty z architektury backendowej");
        publishedEvent.setPlace(aulaF10);
        publishedEvent.setCategoryIds(Set.of(CATEGORY_IT));
        publishedEvent = eventRepository.save(publishedEvent);

        // Wydarzenie DRAFT w tym samym czasie – nie powinno być widoczne w kalendarzu ani blokować sali
        draftEvent = new Event(
                "Szkic wykładu",
                30,
                Instant.parse("2026-06-15T08:30:00Z"),
                Instant.parse("2026-06-15T09:30:00Z"),
                ORGANIZER_ID,
                EventStatus.DRAFT
        );
        draftEvent.setPlace(aulaF10);
        draftEvent = eventRepository.save(draftEvent);

        // Wydarzenie CANCELLED – nie powinno blokować sali w walidatorze konfliktów
        cancelledEvent = new Event(
                "Odwołane seminarium",
                25,
                Instant.parse("2026-06-15T12:00:00Z"),
                Instant.parse("2026-06-15T14:00:00Z"),
                ORGANIZER_ID,
                EventStatus.CANCELLED
        );
        cancelledEvent.setPlace(aulaF10);
        cancelledEvent.setCategoryIds(Set.of(CATEGORY_MATH));
        cancelledEvent = eventRepository.save(cancelledEvent);
    }

    @Test
    void getCalendarEventsReturnsPublishedEventsInPolandTimeAndSkipsDrafts() throws Exception {
        mockMvc.perform(
                        get("/api/calendar/events")
                                .param("start", "2026-06-15T00:00:00+02:00")
                                .param("end", "2026-06-15T13:00:00+02:00")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].eventId").value(publishedEvent.getId().toString()))
                .andExpect(jsonPath("$[0].name").value("Warsztaty Spring Boot"))
                .andExpect(jsonPath("$[0].placeName").value("Aula F10"))
                .andExpect(jsonPath("$[0].availableSeats").value(50))
                .andExpect(jsonPath("$[0].startDate").value(containsString("2026-06-15T10:00:00+02:00")))
                .andExpect(jsonPath("$[0].endDate").value(containsString("2026-06-15T12:00:00+02:00")));
    }

    @Test
    void getCalendarEventsFiltersByTextPlaceAndCategory() throws Exception {
        mockMvc.perform(
                        get("/api/calendar/events")
                                .param("start", "2026-06-15T00:00:00+02:00")
                                .param("end", "2026-06-16T00:00:00+02:00")
                                .param("text", "Spring")
                                .param("placeId", aulaF10.getId().toString())
                                .param("categoryId", CATEGORY_IT.toString())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].eventId").value(publishedEvent.getId().toString()));
    }

    @Test
    void getCalendarEventsReturns400WhenStartIsNotBeforeEnd() throws Exception {
        mockMvc.perform(
                        get("/api/calendar/events")
                                .param("start", "2026-06-15T12:00:00+02:00")
                                .param("end", "2026-06-15T10:00:00+02:00")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Niepoprawny przedział czasowy"));
    }

    @Test
    void getEventPreviewReturnsDetailsWithModule2Link() throws Exception {
        mockMvc.perform(
                        get("/api/calendar/events/{id}/preview", publishedEvent.getId())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value(publishedEvent.getId().toString()))
                .andExpect(jsonPath("$.name").value("Warsztaty Spring Boot"))
                .andExpect(jsonPath("$.description").value("Praktyczne warsztaty z architektury backendowej"))
                .andExpect(jsonPath("$.placeName").value("Aula F10"))
                .andExpect(jsonPath("$.placeAddress").value("ul. Wólczańska 215"))
                .andExpect(jsonPath("$.limit").value(50))
                .andExpect(jsonPath("$.availableSeats").value(50))
                .andExpect(jsonPath("$.detailsUrl").value("/api/events/" + publishedEvent.getId()));
    }

    @Test
    void getEventPreviewReturns404ForDraftAndNonExistentEvent() throws Exception {
        mockMvc.perform(
                        get("/api/calendar/events/{id}/preview", draftEvent.getId())
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Nie znaleziono"));

        mockMvc.perform(get("/api/calendar/events/{id}/preview", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void checkAvailabilityDetectsOverlapInSamePlace() throws Exception {
        String body = """
                {
                  "placeId": "%s",
                  "startDate": "2026-06-15T11:00:00+02:00",
                  "endDate": "2026-06-15T13:00:00+02:00"
                }
                """.formatted(aulaF10.getId());

        mockMvc.perform(
                        post("/api/calendar/event-availability")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasConflict").value(true))
                .andExpect(jsonPath("$.conflictingEvents", hasSize(1)))
                .andExpect(jsonPath("$.conflictingEvents[0].eventId").value(publishedEvent.getId().toString()));
    }

    @Test
    void checkAvailabilityAllowsTouchingTimeSlots() throws Exception {
        // 12:00–14:00 styka się z końcem publishedEvent (10:00–12:00) -> brak konfliktu
        String body = """
                {
                  "placeId": "%s",
                  "startDate": "2026-06-15T12:00:00+02:00",
                  "endDate": "2026-06-15T14:00:00+02:00"
                }
                """.formatted(aulaF10.getId());

        mockMvc.perform(
                        post("/api/calendar/event-availability")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasConflict").value(false))
                .andExpect(jsonPath("$.conflictingEvents", hasSize(0)));
    }

    @Test
    void checkAvailabilityIgnoresDifferentPlaceAndCancelledEvents() throws Exception {
        // Inna sala w tym samym czasie co publishedEvent
        String otherPlaceBody = """
                {
                  "placeId": "%s",
                  "startDate": "2026-06-15T10:30:00+02:00",
                  "endDate": "2026-06-15T11:30:00+02:00"
                }
                """.formatted(salaB20.getId());

        mockMvc.perform(
                        post("/api/calendar/event-availability")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(otherPlaceBody)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasConflict").value(false));

        // Ta sama sala w czasie odwołanego wydarzenia (14:00–16:00 CEST)
        String cancelledSlotBody = """
                {
                  "placeId": "%s",
                  "startDate": "2026-06-15T14:30:00+02:00",
                  "endDate": "2026-06-15T15:30:00+02:00"
                }
                """.formatted(aulaF10.getId());

        mockMvc.perform(
                        post("/api/calendar/event-availability")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(cancelledSlotBody)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasConflict").value(false));
    }

    @Test
    void checkAvailabilityExcludesEditedEventById() throws Exception {
        String body = """
                {
                  "placeId": "%s",
                  "startDate": "2026-06-15T10:00:00+02:00",
                  "endDate": "2026-06-15T12:00:00+02:00",
                  "excludeEventId": "%s"
                }
                """.formatted(aulaF10.getId(), publishedEvent.getId());

        mockMvc.perform(
                        post("/api/calendar/event-availability")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasConflict").value(false))
                .andExpect(jsonPath("$.conflictingEvents", hasSize(0)));
    }

    @Test
    void checkAvailabilityReturns400WhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(
                        post("/api/calendar/event-availability")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.placeId").exists())
                .andExpect(jsonPath("$.errors.startDate").exists())
                .andExpect(jsonPath("$.errors.endDate").exists());
    }

    @Test
    void checkAvailabilityReturns403WhenUserIsNotOrganizer() throws Exception {
        when(authorizationService.hasRole("ORGANIZER")).thenReturn(false);

        String body = """
                {
                  "placeId": "%s",
                  "startDate": "2026-06-15T10:00:00+02:00",
                  "endDate": "2026-06-15T12:00:00+02:00"
                }
                """.formatted(aulaF10.getId());

        mockMvc.perform(
                        post("/api/calendar/event-availability")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Brak dostępu"));
    }
}