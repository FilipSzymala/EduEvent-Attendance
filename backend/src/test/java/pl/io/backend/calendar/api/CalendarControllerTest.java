package pl.io.backend.calendar.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.io.backend.calendar.dto.CalendarTileDto;
import pl.io.backend.calendar.dto.EventPreviewDto;
import pl.io.backend.calendar.dto.responses.ConflictResponseDto;
import pl.io.backend.calendar.exceptions.CalendarEventNotFoundException;
import pl.io.backend.calendar.exceptions.InvalidTimeRangeException;
import pl.io.backend.calendar.services.CalendarService;
import pl.io.backend.calendar.services.ConflictValidatorService;
import pl.io.backend.event.domain.enums.EventStatus;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CalendarControllerTest {

    @Mock
    private CalendarService calendarService;

    @Mock
    private ConflictValidatorService conflictValidatorService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CalendarController controller = new CalendarController(calendarService, conflictValidatorService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new CalendarExceptionHandler())
                .build();
    }

    @Test
    void getCalendarEventsReturns200WithTiles() throws Exception {
        UUID eventId = UUID.randomUUID();
        CalendarTileDto tile = new CalendarTileDto(
                eventId,
                "Warsztaty Java",
                ZonedDateTime.parse("2026-06-15T10:00:00+02:00"),
                ZonedDateTime.parse("2026-06-15T12:00:00+02:00"),
                "Aula F10",
                EventStatus.PUBLISHED,
                25
        );
        when(
                calendarService.getCalendarEvents(
                        any(),
                        any(),
                        any(),
                        any(),
                        any(),
                        any(),
                        any()
                )
        ).thenReturn(List.of(tile));

        mockMvc.perform(
                get("/api/calendar/events")
                        .param("start", "2026-06-15T00:00:00+02:00")
                        .param("end", "2026-06-16T00:00:00+02:00")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].eventId").value(eventId.toString()))
                .andExpect(jsonPath("$[0].name").value("Warsztaty Java"))
                .andExpect(jsonPath("$[0].availableSeats").value(25));
    }

    @Test
    void getCalendarEventsReturns400WhenRequiredParamIsMissing() throws Exception {
        mockMvc.perform(
                get("/api/calendar/events")
                        .param("start", "2026-06-15T00:00:00+02:00")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Niepoprawny format danych"));
    }

    @Test
    void getCalendarEventsReturns400WhenServiceThrowsInvalidTimeRange() throws Exception {
        when(
                calendarService.getCalendarEvents(
                        any(),
                        any(),
                        any(),
                        any(),
                        any(),
                        any(),
                        any()
                )
        ).thenThrow(new InvalidTimeRangeException("Data rozpoczęcia musi być wcześniejsza niż data zakończenia"));

        mockMvc.perform(
                get("/api/calendar/events")
                        .param("start", "2026-06-15T12:00:00+02:00")
                        .param("end", "2026-06-15T10:00:00+02:00")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Niepoprawny przedział czasowy"));
    }

    @Test
    void getEventPreviewReturns200WithPreviewDto() throws Exception {
        UUID eventId = UUID.randomUUID();
        EventPreviewDto preview = new EventPreviewDto(
                eventId,
                "Seminarium AI",
                "Opis",
                ZonedDateTime.parse("2026-06-15T10:00:00+02:00"),
                ZonedDateTime.parse("2026-06-15T12:00:00+02:00"),
                "Aula F10",
                "ul. Wólczańska 215",
                EventStatus.PUBLISHED,
                50,
                30,
                "/api/events/" + eventId
        );
        when(calendarService.getEventPreview(eventId)).thenReturn(preview);

        mockMvc.perform(
                get("/api/calendar/events/{eventId}/preview", eventId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value(eventId.toString()))
                .andExpect(jsonPath("$.detailsUrl").value("/api/events/" + eventId));
    }

    @Test
    void getEventPreviewReturns404WhenEventNotFound() throws Exception {
        UUID missingId = UUID.randomUUID();
        when(
                calendarService.getEventPreview(missingId)
        ).thenThrow(new CalendarEventNotFoundException(missingId));

        mockMvc.perform(
                get("/api/calendar/events/{eventId}/preview", missingId)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Nie znaleziono"));
    }

    @Test
    void getEventPreviewReturns400ForInvalidUuid() throws Exception {
        mockMvc.perform(
                get("/api/calendar/events/niepoprawne-uuid/preview")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Niepoprawny format danych"));
    }

    @Test
    void checkAvailabilityReturns200WithConflictResponse() throws Exception {
        UUID placeId = UUID.randomUUID();
        when(
                conflictValidatorService.checkAvailability(any())
        ).thenReturn(new ConflictResponseDto(false, List.of()));

        String body = """
                {
                  "placeId": "%s",
                  "startDate": "2026-06-15T10:00:00+02:00",
                  "endDate": "2026-06-15T12:00:00+02:00"
                }
                """.formatted(placeId);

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
    void checkAvailabilityReturns400WithFieldErrorsWhenBodyIsInvalid() throws Exception {
        mockMvc.perform(
                post("/api/calendar/event-availability")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Niepoprawne dane"))
                .andExpect(jsonPath("$.errors.placeId").exists())
                .andExpect(jsonPath("$.errors.startDate").exists())
                .andExpect(jsonPath("$.errors.endDate").exists());
    }
}