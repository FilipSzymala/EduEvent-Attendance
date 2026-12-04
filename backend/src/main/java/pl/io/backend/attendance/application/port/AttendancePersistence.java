package pl.io.backend.attendance.application.port;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import pl.io.backend.attendance.domain.Attendance;
import pl.io.backend.attendance.domain.AttendanceDay;
import pl.io.backend.attendance.domain.AttendanceMethod;
import pl.io.backend.attendance.domain.AttendanceRecord;
import pl.io.backend.attendance.domain.AttendanceTag;
import pl.io.backend.attendance.domain.ConfirmationAccess;

public interface AttendancePersistence {
    Attendance initialize(UUID eventId);
    void lock(UUID eventId);
    Optional<AttendanceDay> day(UUID eventId, LocalDate date);
    Optional<AttendanceDay> day(UUID id);
    List<AttendanceDay> days(UUID eventId);
    List<AttendanceDay> closedDays(Instant from, Instant to, Instant now);
    AttendanceDay saveDay(AttendanceDay d);
    Optional<AttendanceRecord> record(UUID dayId, UUID userId);
    List<AttendanceRecord> records(UUID dayId);
    AttendanceRecord saveRecord(AttendanceRecord r);
    UUID createAccess(ConfirmationAccess a);
    Optional<ConfirmationAccess> access(String hash);
    Optional<UUID> eventIdForAccess(String hash);
    void revokeAccess(UUID dayId);
    void revokeAccess(UUID dayId, AttendanceMethod method);
    AttendanceTag addTag(UUID eventId, String name);
    List<AttendanceTag> eventTags(UUID eventId);
    boolean renameTag(UUID eventId, UUID tagId, String name);
    boolean deleteTag(UUID eventId, UUID tagId);
    Map<UUID, List<String>> dayTags(UUID dayId);
    List<String> tags(UUID recordId);
    void setTags(UUID recordId, List<UUID> tagIds);
}
