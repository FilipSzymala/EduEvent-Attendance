package pl.io.backend.event.domain;

import jakarta.persistence.*;
import pl.io.backend.event.domain.enums.EventStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String agenda;

    @Column(name = "seat_limit", nullable = false)
    private int seatLimit;

    @Column(name = "start_date", nullable = false)
    private Instant startDate;

    @Column(name = "end_date", nullable = false)
    private Instant endDate;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EventStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private Place place;

    @ElementCollection
    @CollectionTable(name = "event_categories", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "category_id", nullable = false)
    private Set<UUID> categoryIds = new HashSet<>();

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EventAttachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EventRequirement> requirements = new ArrayList<>();

    protected Event() {}

    public Event(String name, int seatLimit, Instant startDate, Instant endDate, UUID ownerId, EventStatus status) {
        this.name = name;
        this.seatLimit = seatLimit;
        this.startDate = startDate;
        this.endDate = endDate;
        this.ownerId = ownerId;
        this.status = status;
    }

    public boolean isEditable() {
        return status != EventStatus.ENDED && status != EventStatus.ARCHIVED && status != EventStatus.CANCELLED;
    }

    public boolean isDeletable() {
        return status != EventStatus.ENDED && status != EventStatus.ARCHIVED && Instant.now().isBefore(endDate);
    }

    public void addAttachment(EventAttachment attachment) {
        attachments.add(attachment);
        attachment.setEvent(this);
    }

    public void removeAttachment(EventAttachment attachment) {
        attachments.remove(attachment);
        attachment.setEvent(null);
    }

    public void addRequirement(EventRequirement requirement) {
        requirements.add(requirement);
        requirement.setEvent(this);
    }

    public void clearRequirements() {
        requirements.forEach(r -> r.setEvent(null));
        requirements.clear();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAgenda() {
        return agenda;
    }

    public void setAgenda(String agenda) {
        this.agenda = agenda;
    }

    public int getSeatLimit() {
        return seatLimit;
    }

    public void setSeatLimit(int seatLimit) {
        this.seatLimit = seatLimit;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public void setStartDate(Instant startDate) {
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public void setEndDate(Instant endDate) {
        this.endDate = endDate;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public Place getPlace() {
        return place;
    }

    public void setPlace(Place place) {
        this.place = place;
    }

    public Set<UUID> getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(Set<UUID> categoryIds) {
        this.categoryIds = categoryIds;
    }

    public List<EventAttachment> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<EventAttachment> attachments) {
        this.attachments = attachments;
    }

    public List<EventRequirement> getRequirements() {
        return requirements;
    }

    public void setRequirements(List<EventRequirement> requirements) {
        this.requirements = requirements;
    }
}
