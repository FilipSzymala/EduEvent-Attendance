package pl.io.backend.event.integration.provided;

import pl.io.backend.event.domain.Event;
import pl.io.backend.event.domain.enums.AttachmentType;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.domain.enums.RequirementType;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record EventInfo(
        UUID id,
        String name,
        String description,
        String agenda,
        int limit,
        Instant startDate,
        Instant endDate,
        UUID ownerId,
        EventStatus status,
        UUID placeId,
        String placeName,
        String placeAddress,
        Set<UUID> categoryIds,
        List<RequirementInfo> requirements,
        List<AttachmentInfo> attachments
) {
    public record RequirementInfo(RequirementType type, String value) {
    }

    public record AttachmentInfo(UUID id, AttachmentType type, String fileName, String contentType,
                                 long size, String description, String url) {
    }

    public static EventInfo from(Event event) {
        return new EventInfo(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getAgenda(),
                event.getSeatLimit(),
                event.getStartDate(),
                event.getEndDate(),
                event.getOwnerId(),
                event.getStatus(),
                event.getPlace() == null ? null : event.getPlace().getId(),
                event.getPlace() == null ? null : event.getPlace().getName(),
                event.getPlace() == null ? null : event.getPlace().getAddress(),
                Set.copyOf(event.getCategoryIds()),
                event.getRequirements().stream()
                        .map(r -> new RequirementInfo(r.getType(), r.getValue()))
                        .toList(),
                event.getAttachments().stream()
                        .map(a -> new AttachmentInfo(a.getId(), a.getType(), a.getFileName(), a.getContentType(),
                                a.getSize(), a.getDescription(),
                                "/api/events/" + event.getId() + "/attachments/" + a.getId()))
                        .toList()
        );
    }
}