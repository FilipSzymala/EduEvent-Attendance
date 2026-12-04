package pl.io.backend.attendance.adapter.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import pl.io.backend.attendance.adapter.persistence.mapper.AttendanceMethodSetConverter;
import pl.io.backend.attendance.domain.AttendanceMethod;

@Entity
@Table(name = "attendance_day", uniqueConstraints = @UniqueConstraint(name = "uq_attendance_day", columnNames = {"event_id", "attendance_date"}))
public class AttendanceDayEntity {
    @Id
    private UUID id;
    @Column(name = "event_id", nullable = false)
    private UUID eventId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", referencedColumnName = "event_id", insertable = false, updatable = false, nullable = false)
    private AttendanceEntity attendance;
    @Column(name = "attendance_date", nullable = false)
    private LocalDate date;
    @Convert(converter = AttendanceMethodSetConverter.class)
    @Column(name = "methods", nullable = false, length = 32)
    private Set<AttendanceMethod> methods;
    @Column(name = "opens_at", nullable = false)
    private Instant opensAt;
    @Column(name = "closes_at", nullable = false)
    private Instant closesAt;
    @Column(name = "event_starts_at")
    private Instant eventStartsAt;
    @Column(name = "event_ends_at")
    private Instant eventEndsAt;
    public UUID getId() { return id; }
    public UUID getEventId() { return eventId; }
    public LocalDate getDate() { return date; }
    public Set<AttendanceMethod> getMethods() { return methods; }
    public Instant getOpensAt() { return opensAt; }
    public Instant getClosesAt() { return closesAt; }
    public Instant getEventStartsAt() { return eventStartsAt; }
    public Instant getEventEndsAt() { return eventEndsAt; }
    public void setId(UUID id) { this.id = id; }
    public void setEventId(UUID eventId) { this.eventId = eventId; }
    public void setAttendance(AttendanceEntity attendance) { this.attendance = attendance; }
    public AttendanceEntity getAttendance() { return attendance; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setMethods(Set<AttendanceMethod> methods) { this.methods = methods; }
    public void setOpensAt(Instant opensAt) { this.opensAt = opensAt; }
    public void setClosesAt(Instant closesAt) { this.closesAt = closesAt; }
    public void setEventStartsAt(Instant eventStartsAt) { this.eventStartsAt = eventStartsAt; }
    public void setEventEndsAt(Instant eventEndsAt) { this.eventEndsAt = eventEndsAt; }
    public AttendanceDayEntity() {}
}
