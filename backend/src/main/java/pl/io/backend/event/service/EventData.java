package pl.io.backend.event.service;

import pl.io.backend.event.domain.enums.RequirementType;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record EventData(
        String name,
        String description,
        String agenda,
        int limit,
        Instant startDate,
        Instant endDate,
        UUID placeId,
        Set<UUID> categoryIds,
        List<RequirementData> requirements
) {
    public record RequirementData(RequirementType type, String value) {
    }
}