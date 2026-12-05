package pl.io.backend.admin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.io.backend.admin.dto.OrganizerActivity;
import pl.io.backend.admin.dto.UserActivity;
import pl.io.backend.admin.services.AdminActivityService;
import pl.io.backend.attendance.api.AttendanceQueries;
import pl.io.backend.attendance.api.dto.AttendanceHistoryDayDto;
import pl.io.backend.attendance.domain.AttendanceMethod;
import pl.io.backend.attendance.domain.AttendanceStatus;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.service.EventQueryService;
import pl.io.backend.users.api.UserInfo;
import pl.io.backend.users.exceptions.ResourceNotFound;
import pl.io.backend.users.services.UserService;

import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminActivityServiceTest {

    @Mock
    private EventQueryService eventFacade;

    @Mock
    private UserService userService;

    @Mock
    private AttendanceQueries attendanceFacade;

    @InjectMocks
    private AdminActivityService service;

    private EventInfo createEvent(UUID ownerId, EventStatus status) {
        return new EventInfo(
                UUID.randomUUID(),
                "Test Event",
                null,
                null,
                50,
                Instant.now(),
                Instant.now().plusSeconds(3600),
                ownerId,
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
    void returnsEmptyListWhenNoOrganizersExist() {
        when(userService.getUsers()).thenReturn(List.of(
                new UserInfo(UUID.randomUUID(), "admin1", "Jan", "Kowalski", "admin"),
                new UserInfo(UUID.randomUUID(), "part1", "Anna", "Nowak", "participant")
        ));

        List<OrganizerActivity> result = service.getOrganizersActivity();

        assertThat(result).isEmpty();
        verify(userService).getUsers();
        verifyNoInteractions(eventFacade);
    }

    @Test
    void calculatesActivityStatisticsPerOrganizerIncludingDrafts() {
        UUID org1Id = UUID.randomUUID();
        UUID org2Id = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();

        when(userService.getUsers()).thenReturn(List.of(
                new UserInfo(adminId, "admin", "Jan", "Admin", "admin"),
                new UserInfo(org1Id, "org1", "Stefan", "Siarzewski", "organizer"),
                new UserInfo(org2Id, "org2", "Jerzy", "Kiler", "organizer")
        ));

        when(eventFacade.getEvents(any(EventFilter.class))).thenReturn(List.of(
                createEvent(org1Id, EventStatus.DRAFT),
                createEvent(org1Id, EventStatus.PUBLISHED),
                createEvent(org1Id, EventStatus.REGISTRATION_OPEN),
                createEvent(org1Id, EventStatus.IN_PROGRESS),
                createEvent(org1Id, EventStatus.ENDED),
                createEvent(org1Id, EventStatus.CANCELLED),
                createEvent(org1Id, EventStatus.ARCHIVED),
                createEvent(adminId, EventStatus.PUBLISHED)
        ));

        List<OrganizerActivity> result = service.getOrganizersActivity();

        ArgumentCaptor<EventFilter> filterCaptor = ArgumentCaptor.forClass(EventFilter.class);
        verify(eventFacade).getEvents(filterCaptor.capture());
        assertThat(filterCaptor.getValue().statuses()).containsExactlyInAnyOrderElementsOf(EnumSet.allOf(EventStatus.class));

        assertThat(result).hasSize(2);

        OrganizerActivity org1Activity = result.get(0);
        assertThat(org1Activity.organizerId()).isEqualTo(org1Id);
        assertThat(org1Activity.totalEvents()).isEqualTo(7);
        assertThat(org1Activity.activeEvents()).isEqualTo(3);
        assertThat(org1Activity.endedEvents()).isEqualTo(1);
        assertThat(org1Activity.cancelledEvents()).isEqualTo(1);
        assertThat(org1Activity.eventsByStatus().get(EventStatus.DRAFT)).isEqualTo(1);
        assertThat(org1Activity.eventsByStatus().get(EventStatus.ARCHIVED)).isEqualTo(1);
        assertThat(org1Activity.eventsByStatus().get(EventStatus.REGISTRATION_CLOSED)).isEqualTo(0);

        OrganizerActivity org2Activity = result.get(1);
        assertThat(org2Activity.organizerId()).isEqualTo(org2Id);
        assertThat(org2Activity.totalEvents()).isEqualTo(0);
        assertThat(org2Activity.activeEvents()).isEqualTo(0);
        assertThat(org2Activity.endedEvents()).isEqualTo(0);
        assertThat(org2Activity.cancelledEvents()).isEqualTo(0);
        assertThat(org2Activity.eventsByStatus()).hasSize(EventStatus.values().length);
        assertThat(org2Activity.eventsByStatus().values()).containsOnly(0L);
    }

    @Test
    void throwsResourceNotFoundWhenGettingActivityForMissingUser() {
        UUID userId = UUID.randomUUID();
        when(userService.exists(userId)).thenReturn(false);

        assertThatThrownBy(() -> service.getUserActivity(userId))
                .isInstanceOf(ResourceNotFound.class)
                .hasMessage("User not found");
        verify(userService).exists(userId);
        verifyNoInteractions(attendanceFacade);
    }

    @Test
    void calculatesUserActivityFromAttendanceHistory() {
        UUID userId = UUID.randomUUID();
        UUID event1 = UUID.randomUUID();
        UUID event2 = UUID.randomUUID();

        when(userService.exists(userId)).thenReturn(true);
        when(attendanceFacade.findByUserId(userId)).thenReturn(List.of(
                new AttendanceHistoryDayDto(event1, LocalDate.of(2026, 5, 1), AttendanceStatus.PRESENT, Instant.now(), AttendanceMethod.QR),
                new AttendanceHistoryDayDto(event1, LocalDate.of(2026, 5, 2), AttendanceStatus.PRESENT, Instant.now(), AttendanceMethod.MANUAL),
                new AttendanceHistoryDayDto(event2, LocalDate.of(2026, 5, 3), AttendanceStatus.ABSENT, null, null),
                new AttendanceHistoryDayDto(event2, LocalDate.of(2026, 5, 4), AttendanceStatus.PENDING, null, null)
        ));

        UserActivity result = service.getUserActivity(userId);

        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.totalEvents()).isEqualTo(2);
        assertThat(result.totalAttendanceDays()).isEqualTo(4);
        assertThat(result.presentDays()).isEqualTo(2);
        assertThat(result.absentDays()).isEqualTo(1);
        assertThat(result.pendingDays()).isEqualTo(1);
        assertThat(result.attendanceRate()).isEqualTo(2.0 / 3.0);
        assertThat(result.attendanceByStatus())
                .containsEntry(AttendanceStatus.PRESENT, 2L)
                .containsEntry(AttendanceStatus.ABSENT, 1L)
                .containsEntry(AttendanceStatus.PENDING, 1L);
        verify(attendanceFacade).findByUserId(userId);
    }

    @Test
    void returnsZeroStatsAndNullRateWhenUserHasNoAttendanceHistory() {
        UUID userId = UUID.randomUUID();
        when(userService.exists(userId)).thenReturn(true);
        when(attendanceFacade.findByUserId(userId)).thenReturn(List.of());

        UserActivity result = service.getUserActivity(userId);

        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.totalEvents()).isEqualTo(0);
        assertThat(result.totalAttendanceDays()).isEqualTo(0);
        assertThat(result.presentDays()).isEqualTo(0);
        assertThat(result.absentDays()).isEqualTo(0);
        assertThat(result.pendingDays()).isEqualTo(0);
        assertThat(result.attendanceRate()).isNull();
        assertThat(result.attendanceByStatus()).hasSize(AttendanceStatus.values().length);
        assertThat(result.attendanceByStatus().values()).containsOnly(0L);
    }
}
