package pl.io.backend.admin.services;

import org.springframework.stereotype.Service;
import pl.io.backend.admin.dto.OrganizerActivity;
import pl.io.backend.admin.dto.UserActivity;
import pl.io.backend.attendance.api.AttendanceQueries;
import pl.io.backend.attendance.api.dto.AttendanceHistoryDayDto;
import pl.io.backend.attendance.domain.AttendanceStatus;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.service.EventQueryService;
import pl.io.backend.users.api.UserInfo;
import pl.io.backend.users.exceptions.ResourceNotFound;
import pl.io.backend.users.services.UserService;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdminActivityService {
    private static final Set<EventStatus> ACTIVE_STATUSES = EnumSet.of(
            EventStatus.PUBLISHED,
            EventStatus.REGISTRATION_OPEN,
            EventStatus.REGISTRATION_CLOSED,
            EventStatus.IN_PROGRESS
    );

    //private final RegistrationFacade registrationFacade;

    private final EventQueryService eventFacade;

    private final UserService userService;

    private final AttendanceQueries attendanceFacade;

    public AdminActivityService(
            EventQueryService eventFacade,
            UserService userService,
            AttendanceQueries attendanceFacade
    ) {
        this.eventFacade = eventFacade;
        this.userService = userService;
        this.attendanceFacade = attendanceFacade;
    }

    public UserActivity getUserActivity(UUID userId) {
        if (!userService.exists(userId)) {
            throw new ResourceNotFound("User not found");
        }

        List<AttendanceHistoryDayDto> history = attendanceFacade.findByUserId(userId);
        return toUserActivity(userId, history);
    }

    public List<OrganizerActivity> getOrganizersActivity() {
        List<UserInfo> organizers = userService.getUsers().stream()
                .filter(userInfo -> "organizer".equals(userInfo.role()))
                .toList();

        if (organizers.isEmpty()) {
            return List.of();
        }

        EventFilter allStatusesFilter = new EventFilter(
                null, null, null, null, null, null, EnumSet.allOf(EventStatus.class)
        );
        Map<UUID, List<EventInfo>> eventsByOwner = eventFacade.getEvents(allStatusesFilter).stream()
                .filter(event -> event.ownerId() != null)
                .collect(Collectors.groupingBy(EventInfo::ownerId));

        return organizers.stream()
                .map(organizer -> toOrganizerActivity(
                        organizer.id(),
                        eventsByOwner.getOrDefault(organizer.id(), List.of())
                ))
                .toList();
    }

    private UserActivity toUserActivity(UUID userId, List<AttendanceHistoryDayDto> history) {
        Map<AttendanceStatus, Long> countsByStatus = new EnumMap<>(AttendanceStatus.class);
        for (AttendanceStatus status : AttendanceStatus.values()) {
            countsByStatus.put(status, 0L);
        }

        for (AttendanceHistoryDayDto day : history) {
            if (day.status() != null) {
                countsByStatus.merge(day.status(), 1L, Long::sum);
            }
        }

        long totalEvents = history.stream()
                .map(AttendanceHistoryDayDto::eventId)
                .filter(Objects::nonNull)
                .distinct()
                .count();
        long presentDays = countsByStatus.getOrDefault(AttendanceStatus.PRESENT, 0L);
        long absentDays = countsByStatus.getOrDefault(AttendanceStatus.ABSENT, 0L);
        long pendingDays = countsByStatus.getOrDefault(AttendanceStatus.PENDING, 0L);
        long closedDays = presentDays + absentDays;
        Double attendanceRate = closedDays == 0 ? null : (double) presentDays / closedDays;

        return new UserActivity(
                userId,
                totalEvents,
                history.size(),
                presentDays,
                absentDays,
                pendingDays,
                attendanceRate,
                Collections.unmodifiableMap(countsByStatus)
        );
    }

    private OrganizerActivity toOrganizerActivity(UUID organizerId, List<EventInfo> events) {
        Map<EventStatus, Long> countsByStatus = new EnumMap<>(EventStatus.class);
        for (EventStatus status : EventStatus.values()) {
            countsByStatus.put(status, 0L);
        }

        for (EventInfo event : events) {
            if (event.status() != null) {
                countsByStatus.merge(event.status(), 1L, Long::sum);
            }
        }

        long activeEvents = ACTIVE_STATUSES.stream()
                .mapToLong(status -> countsByStatus.getOrDefault(status, 0L))
                .sum();
        long endedEvents = countsByStatus.getOrDefault(EventStatus.ENDED, 0L);
        long cancelledEvents = countsByStatus.getOrDefault(EventStatus.CANCELLED, 0L);

        return new OrganizerActivity(
                organizerId,
                events.size(),
                activeEvents,
                endedEvents,
                cancelledEvents,
                Collections.unmodifiableMap(countsByStatus)
        );
    }
}
