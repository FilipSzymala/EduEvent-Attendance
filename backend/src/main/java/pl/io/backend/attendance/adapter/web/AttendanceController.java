package pl.io.backend.attendance.adapter.web;

import jakarta.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.io.backend.attendance.adapter.web.dto.AssignAttendanceTagsRequest;
import pl.io.backend.attendance.adapter.web.dto.AttendanceTagNameRequest;
import pl.io.backend.attendance.adapter.web.dto.ConfigureAttendanceDayRequest;
import pl.io.backend.attendance.adapter.web.dto.ConfirmationTokenRequest;
import pl.io.backend.attendance.adapter.web.dto.IssueConfirmationAccessRequest;
import pl.io.backend.attendance.adapter.web.dto.UpdateAttendanceNoteRequest;
import pl.io.backend.attendance.api.AttendanceQueries;
import pl.io.backend.attendance.api.dto.AttendanceContextDto;
import pl.io.backend.attendance.api.dto.AttendanceDayDto;
import pl.io.backend.attendance.api.dto.AttendanceEntryDto;
import pl.io.backend.attendance.api.dto.AttendanceHistoryDayDto;
import pl.io.backend.attendance.api.dto.AttendanceQuery;
import pl.io.backend.attendance.api.dto.AttendanceSort;
import pl.io.backend.attendance.api.dto.AttendanceStatisticsDto;
import pl.io.backend.attendance.api.dto.AttendanceTagDto;
import pl.io.backend.attendance.api.dto.ConfirmationAccessPreviewDto;
import pl.io.backend.attendance.api.dto.DailyAttendanceDto;
import pl.io.backend.attendance.api.dto.IssuedConfirmationAccessDto;
import pl.io.backend.attendance.api.dto.PageDto;
import pl.io.backend.attendance.application.AttendanceService;
import pl.io.backend.attendance.domain.AttendanceStatus;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceService service;
    private final AttendanceQueries queries;
    public AttendanceController(AttendanceService service, AttendanceQueries queries) {
        this.service = service; this.queries = queries;
    }
    @PutMapping("/events/{eventId}")
    public AttendanceContextDto initialize(@PathVariable UUID eventId) { return service.initialize(eventId); }
    @GetMapping("/events/{eventId}/days")
    public List<AttendanceDayDto> days(@PathVariable UUID eventId) { return service.days(eventId); }
    @PutMapping("/events/{eventId}/days/{date}")
    public AttendanceDayDto configure(@PathVariable UUID eventId, @PathVariable LocalDate date, @Valid @RequestBody ConfigureAttendanceDayRequest body) {
        return service.configure(eventId, date, body.methods(), body.opensAt(), body.closesAt());
    }
    @GetMapping("/events/{eventId}/days/{date}/participants")
    public PageDto<AttendanceEntryDto> participants(@PathVariable UUID eventId, @PathVariable LocalDate date,
            @RequestParam(required = false) String name, @RequestParam(required = false) UUID participantId,
            @RequestParam(required = false) AttendanceStatus status, @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "NAME") AttendanceSort sort, @RequestParam(defaultValue = "false") boolean descending,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        return service.list(eventId, date, new AttendanceQuery(name, participantId, status, tag, sort, descending, page, size));
    }
    @PutMapping("/events/{eventId}/days/{date}/participants/{userId}/confirmation")
    public AttendanceEntryDto manual(@PathVariable UUID eventId, @PathVariable LocalDate date, @PathVariable UUID userId) {
        return service.confirmManual(eventId, date, userId);
    }
    @DeleteMapping("/events/{eventId}/days/{date}/participants/{userId}/confirmation")
    public AttendanceEntryDto cancel(@PathVariable UUID eventId, @PathVariable LocalDate date, @PathVariable UUID userId) {
        return service.cancel(eventId, date, userId);
    }
    @PutMapping("/events/{eventId}/days/{date}/participants/{userId}/note")
    public AttendanceEntryDto note(@PathVariable UUID eventId, @PathVariable LocalDate date, @PathVariable UUID userId,
                       @Valid @RequestBody UpdateAttendanceNoteRequest body) {
        return service.note(eventId, date, userId, body.note());
    }
    @PutMapping("/events/{eventId}/days/{date}/participants/{userId}/tags")
    public AttendanceEntryDto assignTags(@PathVariable UUID eventId, @PathVariable LocalDate date, @PathVariable UUID userId,
                           @Valid @RequestBody AssignAttendanceTagsRequest body) {
        return service.assignTags(eventId, date, userId, body.tagIds());
    }
    @GetMapping("/events/{eventId}/tags")
    public List<AttendanceTagDto> tags(@PathVariable UUID eventId) { return service.tags(eventId); }
    @PostMapping("/events/{eventId}/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceTagDto createTag(@PathVariable UUID eventId, @Valid @RequestBody AttendanceTagNameRequest body) {
        return service.createTag(eventId, body.name());
    }
    @PutMapping("/events/{eventId}/tags/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void renameTag(@PathVariable UUID eventId, @PathVariable UUID tagId, @Valid @RequestBody AttendanceTagNameRequest body) {
        service.renameTag(eventId, tagId, body.name());
    }
    @DeleteMapping("/events/{eventId}/tags/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTag(@PathVariable UUID eventId, @PathVariable UUID tagId) { service.deleteTag(eventId, tagId); }
    @PostMapping("/events/{eventId}/days/{date}/accesses")
    @ResponseStatus(HttpStatus.CREATED)
    public IssuedConfirmationAccessDto issueAccess(@PathVariable UUID eventId, @PathVariable LocalDate date,
                                    @Valid @RequestBody IssueConfirmationAccessRequest body) {
        return service.issueAccess(eventId, date, body.method(), body.expiresAt());
    }
    @DeleteMapping("/events/{eventId}/days/{date}/accesses")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeAccess(@PathVariable UUID eventId, @PathVariable LocalDate date) { service.revokeAccess(eventId, date); }
    @PostMapping("/accesses/preview")
    public ConfirmationAccessPreviewDto preview(@Valid @RequestBody ConfirmationTokenRequest body) { return service.preview(body.token()); }
    @PostMapping("/confirmations")
    public AttendanceHistoryDayDto confirm(@Valid @RequestBody ConfirmationTokenRequest body) { return service.confirm(body.token()); }
    @DeleteMapping("/me/events/{eventId}/days/{date}/confirmation")
    public AttendanceHistoryDayDto cancelOwn(@PathVariable UUID eventId, @PathVariable LocalDate date) {
        return service.cancelOwn(eventId, date);
    }
    @GetMapping("/me/history")
    public List<AttendanceHistoryDayDto> ownHistory(@RequestParam(required = false) UUID eventId) { return service.ownHistory(eventId); }
    @GetMapping("/events/{eventId}/statistics")
    public List<DailyAttendanceDto> read(@PathVariable UUID eventId) { return queries.read(eventId); }
    @GetMapping("/admin/users/{userId}/history")
    public List<AttendanceHistoryDayDto> history(@PathVariable UUID userId) { return queries.findByUserId(userId); }
    @GetMapping("/admin/statistics")
    public AttendanceStatisticsDto statistics(@RequestParam Instant from, @RequestParam Instant to) { return queries.statistics(from, to); }
}
