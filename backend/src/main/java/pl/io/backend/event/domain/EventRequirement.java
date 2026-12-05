package pl.io.backend.event.domain;

import jakarta.persistence.*;
import pl.io.backend.event.domain.enums.RequirementType;

import java.util.UUID;

@Entity
@Table(name = "event_requirements")
public class EventRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequirementType type;

    @Column(length = 200)
    private String value;

    protected EventRequirement() {}

    public EventRequirement(RequirementType type, String value) {
        this.type = type;
        this.value = value;
    }

    public UUID getId() { return id; }
    public Event getEvent() { return event; }
    public RequirementType getType() { return type; }
    public String getValue() { return value; }
    void setEvent(Event event) { this.event = event; }
}
