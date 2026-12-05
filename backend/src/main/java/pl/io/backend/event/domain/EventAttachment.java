package pl.io.backend.event.domain;

import jakarta.persistence.*;
import pl.io.backend.event.domain.enums.AttachmentType;

import java.util.UUID;

@Entity
@Table(name = "event_attachments")
public class EventAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(nullable = false)
    private long size;

    @Column(length = 300)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttachmentType type;

    protected EventAttachment() {
    }

    public EventAttachment(String fileName, String contentType, long size, String description, AttachmentType type) {
        this.fileName = fileName;
        this.contentType = contentType;
        this.size = size;
        this.description = description;
        this.type = type;
    }

    void setEvent(Event event) { this.event = event; }

    public UUID getId() { return id; }
    public Event getEvent() { return event; }
    public String getFileName() { return fileName; }
    public String getContentType() { return contentType; }
    public long getSize() { return size; }
    public String getDescription() { return description; }
    public AttachmentType getType() { return type; }
}
