package pl.io.backend.attendance.adapter.persistence.mapper;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.stereotype.Component;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceDayEntity;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceEntity;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceRecordEntity;
import pl.io.backend.attendance.adapter.persistence.entity.AttendanceTagEntity;
import pl.io.backend.attendance.adapter.persistence.entity.ConfirmationAccessEntity;
import pl.io.backend.attendance.domain.Attendance;
import pl.io.backend.attendance.domain.AttendanceDay;
import pl.io.backend.attendance.domain.AttendanceRecord;
import pl.io.backend.attendance.domain.AttendanceTag;
import pl.io.backend.attendance.domain.ConfirmationAccess;

@Component
public class AttendanceEntityMapper {
    public Attendance toDomain(AttendanceEntity entity) {
        return new Attendance(entity.getId(), entity.getEventId());
    }

    public AttendanceDay toDomain(AttendanceDayEntity entity) {
        return new AttendanceDay(entity.getId(), entity.getEventId(), entity.getDate(), entity.getMethods(),
                entity.getOpensAt(), entity.getClosesAt(), entity.getEventStartsAt(), entity.getEventEndsAt());
    }

    public AttendanceRecord toDomain(AttendanceRecordEntity entity) {
        return new AttendanceRecord(entity.getId(), entity.getDay().getId(), entity.getUserId(), entity.getConfirmedAt(),
                entity.getMethod(), entity.getConfirmedBy(), entity.getNote(), entity.getCancelledAt(), entity.getCancelledBy());
    }

    public ConfirmationAccess toDomain(ConfirmationAccessEntity entity) {
        return new ConfirmationAccess(entity.getId(), entity.getDay().getId(), entity.getMethod(),
                entity.getTokenHash(), entity.getExpiresAt(), entity.isRevoked());
    }

    public AttendanceTag toDomain(AttendanceTagEntity entity) {
        return new AttendanceTag(entity.getId(), entity.getEventId(), entity.getName());
    }

    public AttendanceEntity createContextEntity(UUID eventId) {
        AttendanceEntity entity = new AttendanceEntity();
        entity.setId(UUID.randomUUID());
        entity.setEventId(eventId);
        return entity;
    }

    public void updateEntity(AttendanceDay day, AttendanceDayEntity entity) {
        entity.setId(day.id());
        entity.setEventId(day.eventId());
        entity.setDate(day.date());
        entity.setMethods(day.methods());
        entity.setOpensAt(day.opensAt());
        entity.setClosesAt(day.closesAt());
        entity.setEventStartsAt(normalizeTimestamp(day.eventStartsAt()));
        entity.setEventEndsAt(normalizeTimestamp(day.eventEndsAt()));
    }

    public void updateEntity(AttendanceRecord record, AttendanceRecordEntity entity, AttendanceDayEntity dayEntity) {
        entity.setId(record.id());
        entity.setDay(dayEntity);
        entity.setUserId(record.userId());
        entity.setConfirmedAt(normalizeTimestamp(record.confirmedAt()));
        entity.setMethod(record.method());
        entity.setConfirmedBy(record.confirmedBy());
        entity.setNote(record.note());
        entity.setCancelledAt(normalizeTimestamp(record.cancelledAt()));
        entity.setCancelledBy(record.cancelledBy());
    }

    public ConfirmationAccessEntity toEntity(ConfirmationAccess access, AttendanceDayEntity dayEntity) {
        ConfirmationAccessEntity entity = new ConfirmationAccessEntity();
        entity.setId(access.id());
        entity.setDay(dayEntity);
        entity.setMethod(access.method());
        entity.setTokenHash(access.tokenHash());
        entity.setExpiresAt(access.expiresAt());
        entity.setRevoked(access.revoked());
        return entity;
    }

    public AttendanceTagEntity createTagEntity(UUID eventId, String name) {
        AttendanceTagEntity entity = new AttendanceTagEntity();
        entity.setId(UUID.randomUUID());
        entity.setEventId(eventId);
        entity.setName(name);
        return entity;
    }

    // PostgreSQL persists microseconds; the initial response and subsequent reads must agree.
    private Instant normalizeTimestamp(Instant timestamp) {
        return timestamp == null ? null : timestamp.truncatedTo(ChronoUnit.MICROS);
    }
}
