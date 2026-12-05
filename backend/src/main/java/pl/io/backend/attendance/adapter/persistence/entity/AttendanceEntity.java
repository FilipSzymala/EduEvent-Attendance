package pl.io.backend.attendance.adapter.persistence.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "attendance")
public class AttendanceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventId;
    public UUID getId() { return id; }
    public UUID getEventId() { return eventId; }
    public void setId(UUID id) { this.id = id; }
    public void setEventId(UUID eventId) { this.eventId = eventId; }
    public AttendanceEntity() {}
}
