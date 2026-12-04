package pl.io.backend.attendance.adapter.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import pl.io.backend.attendance.domain.AttendanceMethod;

@Entity
@Table(name = "attendance_record", uniqueConstraints = @UniqueConstraint(name = "uq_attendance_person_day", columnNames = {"day_id", "user_id"}))
public class AttendanceRecordEntity {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "day_id", nullable = false)
    private AttendanceDayEntity day;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "confirmed_at")
    private Instant confirmedAt;
    @Enumerated(EnumType.STRING)
    @Column(name = "method", length = 16)
    private AttendanceMethod method;
    @Column(name = "confirmed_by")
    private UUID confirmedBy;
    @Column(name = "note", length = 2000)
    private String note;
    @Column(name = "cancelled_at")
    private Instant cancelledAt;
    @Column(name = "cancelled_by")
    private UUID cancelledBy;
    @ManyToMany
    @JoinTable(name = "attendance_record_tag", joinColumns = @JoinColumn(name = "record_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<AttendanceTagEntity> tags = new HashSet<>();
    public UUID getId() { return id; }
    public AttendanceDayEntity getDay() { return day; }
    public UUID getUserId() { return userId; }
    public Instant getConfirmedAt() { return confirmedAt; }
    public AttendanceMethod getMethod() { return method; }
    public UUID getConfirmedBy() { return confirmedBy; }
    public String getNote() { return note; }
    public Instant getCancelledAt() { return cancelledAt; }
    public UUID getCancelledBy() { return cancelledBy; }
    public Set<AttendanceTagEntity> getTags() { return tags; }
    public void setId(UUID id) { this.id = id; }
    public void setDay(AttendanceDayEntity day) { this.day = day; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public void setConfirmedAt(Instant confirmedAt) { this.confirmedAt = confirmedAt; }
    public void setMethod(AttendanceMethod method) { this.method = method; }
    public void setConfirmedBy(UUID confirmedBy) { this.confirmedBy = confirmedBy; }
    public void setNote(String note) { this.note = note; }
    public void setCancelledAt(Instant cancelledAt) { this.cancelledAt = cancelledAt; }
    public void setCancelledBy(UUID cancelledBy) { this.cancelledBy = cancelledBy; }
    public void setTags(Set<AttendanceTagEntity> tags) { this.tags = tags; }
    public AttendanceRecordEntity() {}
}
