package pl.io.backend.attendance.adapter.web;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.io.backend.attendance.api.AttendanceQueries;
import pl.io.backend.attendance.application.AttendanceException;
import pl.io.backend.attendance.application.AttendanceService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static pl.io.backend.attendance.application.AttendanceException.Kind.*;

class AttendanceControllerTest {
    private final AttendanceService service = mock(AttendanceService.class);
    private MockMvc mvc;
    @BeforeEach void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new AttendanceController(service, mock(AttendanceQueries.class)))
                .setControllerAdvice(new AttendanceErrorHandler()).build();
    }
    @Test void selfConfirmationExposesOnlyOwnAttendanceState() throws Exception {
        when(service.confirm("token")).thenReturn(new pl.io.backend.attendance.api.dto.AttendanceHistoryDayDto(
                UUID.randomUUID(), java.time.LocalDate.of(2026,12,3),
                pl.io.backend.attendance.domain.AttendanceStatus.PRESENT,
                java.time.Instant.parse("2026-12-03T11:00:00Z"),
                pl.io.backend.attendance.domain.AttendanceMethod.QR));
        mvc.perform(post("/api/attendance/confirmations").contentType("application/json").content("{\"token\":\"token\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PRESENT"))
                .andExpect(jsonPath("$.note").doesNotExist()).andExpect(jsonPath("$.tags").doesNotExist())
                .andExpect(jsonPath("$.confirmedBy").doesNotExist());
    }
    @Test void rejectsMissingToken() throws Exception {
        mvc.perform(post("/api/attendance/confirmations").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        verifyNoInteractions(service);
    }
    @Test void malformedIdentifierReturnsStableError() throws Exception {
        mvc.perform(get("/api/attendance/events/not-a-uuid/days"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }
    @Test void ownHistoryDoesNotAcceptUserIdentityFromRequest() throws Exception {
        mvc.perform(get("/api/attendance/me/history").param("userId", UUID.randomUUID().toString()))
                .andExpect(status().isOk());
        verify(service).ownHistory(null);
    }
    @Test void mapsAuthenticationFailureToProblemDetail() throws Exception {
        when(service.ownHistory(null)).thenThrow(new AttendanceException(UNAUTHENTICATED, "AUTHENTICATION_REQUIRED", "Authentication required"));
        mvc.perform(get("/api/attendance/me/history")).andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
    }
    @Test void rejectsMutationByGet() throws Exception {
        mvc.perform(get("/api/attendance/confirmations")).andExpect(status().isMethodNotAllowed());
        verifyNoInteractions(service);
    }
}
