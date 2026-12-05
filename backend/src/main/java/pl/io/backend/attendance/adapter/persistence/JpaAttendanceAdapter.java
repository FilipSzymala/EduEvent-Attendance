package pl.io.backend.attendance.adapter.persistence;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceDayEntity;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceEntity;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceRecordEntity;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceTagEntity;
import pl.io.backend.attendance.adapter.persistence.mapper.AttendanceEntityMapper;
import pl.io.backend.attendance.adapter.persistence.repository.AttendanceDayRepository;
import pl.io.backend.attendance.adapter.persistence.repository.AttendanceRecordRepository;
import pl.io.backend.attendance.adapter.persistence.repository.AttendanceRepository;
import pl.io.backend.attendance.adapter.persistence.repository.AttendanceTagRepository;
import pl.io.backend.attendance.adapter.persistence.repository.ConfirmationAccessRepository;
import pl.io.backend.attendance.application.port.AttendancePersistence;
import pl.io.backend.attendance.domain.Attendance;
import pl.io.backend.attendance.domain.AttendanceDay;
import pl.io.backend.attendance.domain.AttendanceMethod;
import pl.io.backend.attendance.domain.AttendanceRecord;
import pl.io.backend.attendance.domain.AttendanceTag;
import pl.io.backend.attendance.domain.ConfirmationAccess;

@Repository
@Transactional
public class JpaAttendanceAdapter implements AttendancePersistence {
    private final AttendanceRepository contexts;
    private final AttendanceDayRepository days;
    private final AttendanceRecordRepository records;
    private final ConfirmationAccessRepository accesses;
    private final AttendanceTagRepository tags;
    private final AttendanceEntityMapper mapper;
    private final AttendanceContextInitializer initializer;

    public JpaAttendanceAdapter(AttendanceRepository contexts, AttendanceDayRepository days, AttendanceRecordRepository records,
                                ConfirmationAccessRepository accesses, AttendanceTagRepository tags, AttendanceEntityMapper mapper, AttendanceContextInitializer initializer) {
        this.contexts = contexts;
        this.days = days;
        this.records = records;
        this.accesses = accesses;
        this.tags = tags;
        this.mapper = mapper;
        this.initializer = initializer;
    }
    @Override public Attendance initialize(UUID eventId) {
        Optional<AttendanceEntity> existing = contexts.findByEventId(eventId);
        if (existing.isPresent()) return mapper.toDomain(existing.get());
        try {
            return initializer.initialize(eventId);
        } catch (DataIntegrityViolationException conflict) {
            // Another transaction created the same context. Its unique-key check has completed,
            // and the failed REQUIRES_NEW transaction is already rolled back by the proxy.
            return contexts.findByEventId(eventId).map(mapper::toDomain).orElseThrow(() -> conflict);
        }
    }

    @Override public void lock(UUID eventId) {
        contexts.lockByEventId(eventId).orElseThrow(() -> new pl.io.backend.attendance.application.AttendanceException(
                pl.io.backend.attendance.application.AttendanceException.Kind.NOT_FOUND, "CONTEXT_NOT_FOUND", "Attendance context not found"));
    }
    @Override public Optional<AttendanceDay> day(UUID eventId, LocalDate date) {
        return days.findByEventIdAndDate(eventId, date).map(mapper::toDomain);
    }
    @Override public Optional<AttendanceDay> day(UUID id) { return days.findById(id).map(mapper::toDomain); }
    @Override public List<AttendanceDay> days(UUID eventId) {
        return days.findByEventIdOrderByDate(eventId).stream().map(mapper::toDomain).toList();
    }
    @Override public List<AttendanceDay> closedDays(Instant from, Instant to, Instant now) {
        return days.findClosed(from, to, now).stream().map(mapper::toDomain).toList();
    }
    @Override public AttendanceDay saveDay(AttendanceDay day) {
        AttendanceDayEntity entity = day.id() == null ? new AttendanceDayEntity() : days.findById(day.id()).orElseThrow();
        mapper.updateEntity(day, entity);
        return mapper.toDomain(days.save(entity));
    }
    @Override public Optional<AttendanceRecord> record(UUID dayId, UUID userId) {
        return records.findByDay_IdAndUserId(dayId, userId).map(mapper::toDomain);
    }
    @Override public List<AttendanceRecord> records(UUID dayId) {
        return records.findByDay_Id(dayId).stream().map(mapper::toDomain).toList();
    }
    @Override public AttendanceRecord saveRecord(AttendanceRecord record) {
        AttendanceRecordEntity entity = record.id() == null ? new AttendanceRecordEntity() : records.findById(record.id()).orElseThrow();
        mapper.updateEntity(record, entity, days.getReferenceById(record.dayId()));
        return mapper.toDomain(records.save(entity));
    }
    @Override public UUID createAccess(ConfirmationAccess access) {
        var entity = accesses.save(mapper.toEntity(access, days.getReferenceById(access.dayId())));
        return accesses.save(entity).getId();
    }
    @Override public Optional<UUID> eventIdForAccess(String hash) { return accesses.findEventIdByTokenHash(hash); }
    @Override public Optional<ConfirmationAccess> access(String hash) { return accesses.findByTokenHash(hash).map(mapper::toDomain); }
    @Override public void revokeAccess(UUID dayId) {
        accesses.findByDay_IdAndRevokedFalse(dayId).forEach(a -> a.setRevoked(true));
    }
    @Override public void revokeAccess(UUID dayId, AttendanceMethod method) {
        accesses.findByDay_IdAndMethodAndRevokedFalse(dayId, method).forEach(a -> a.setRevoked(true));
    }
    @Override public AttendanceTag addTag(UUID eventId, String name) {
        return mapper.toDomain(tags.findByEventIdAndName(eventId, name)
                .orElseGet(() -> tags.save(mapper.createTagEntity(eventId, name))));
    }
    @Override public List<AttendanceTag> eventTags(UUID eventId) {
        return tags.findByEventIdOrderByName(eventId).stream().map(mapper::toDomain).toList();
    }
    @Override public boolean renameTag(UUID eventId, UUID tagId, String name) {
        Optional<AttendanceTagEntity> tag = tags.findByIdAndEventId(tagId, eventId);
        tag.ifPresent(t -> t.setName(name));
        return tag.isPresent();
    }
    @Override public boolean deleteTag(UUID eventId, UUID tagId) {
        Optional<AttendanceTagEntity> tag = tags.findByIdAndEventId(tagId, eventId);
        if (tag.isEmpty()) return false;
        records.findUsingTag(tagId).forEach(r -> r.getTags().removeIf(t -> t.getId().equals(tagId)));
        records.flush();
        tags.delete(tag.get());
        return true;
    }
    @Override public Map<UUID, List<String>> dayTags(UUID dayId) {
        return records.findWithTags(dayId).stream().collect(Collectors.toMap(r -> r.getId(), this::tagNames));
    }
    @Override public List<String> tags(UUID recordId) {
        return records.findById(recordId).map(this::tagNames).orElseGet(List::of);
    }
    @Override public void setTags(UUID recordId, List<UUID> tagIds) {
        AttendanceRecordEntity record = records.findById(recordId).orElseThrow();
        record.getTags().clear();
        record.getTags().addAll(tags.findAllById(new HashSet<>(tagIds)));
    }
    private List<String> tagNames(AttendanceRecordEntity record) {
        return record.getTags().stream().map(AttendanceTagEntity::getName).sorted().toList();
    }
}
