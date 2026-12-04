package pl.io.backend.attendance.adapter.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;

@Entity
@Table(name = "attendance_tag", uniqueConstraints = @UniqueConstraint(name = "uq_attendance_tag", columnNames = {"event_id", "name"}))
public class AttendanceTagEntity {
    @Id
    private UUID id;
    @Column(name = "event_id", nullable = false)
    private UUID eventId;
    @Column(name = "name", nullable = false, length = 80)
    private String name;
    public UUID getId() { return id; }
    public String getName() { return name; }
    public UUID getEventId() { return eventId; }
    public void setId(UUID id) { this.id = id; }
    public void setEventId(UUID eventId) { this.eventId = eventId; }
    public void setName(String name) { this.name = name; }
    public AttendanceTagEntity() {}
}
