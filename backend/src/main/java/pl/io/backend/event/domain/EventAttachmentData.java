package pl.io.backend.event.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

@Entity
@Table(name = "event_attachment_data")
public class EventAttachmentData {

    @Id
    private UUID id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attachment_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private EventAttachment attachment;

    @Column(nullable = false)
    private byte[] content;

    protected EventAttachmentData() {
    }

    public EventAttachmentData(EventAttachment attachment, byte[] content) {
        this.attachment = attachment;
        this.content = content;
    }

    public UUID getId() { return id; }
    public byte[] getContent() { return content; }
}