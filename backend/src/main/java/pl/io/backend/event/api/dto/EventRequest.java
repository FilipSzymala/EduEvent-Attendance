package pl.io.backend.event.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import pl.io.backend.event.domain.enums.RequirementType;
import pl.io.backend.event.service.EventData;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record EventRequest(
        @NotBlank(message = "Nazwa jest wymagana")
        @Size(max = 200, message = "Nazwa może mieć najwyżej 200 znaków")
        String name,

        String description,

        String agenda,

        @Positive(message = "Limit miejsc musi być większy od zera")
        int limit,

        @NotNull(message = "Data rozpoczęcia jest wymagana")
        Instant startDate,

        @NotNull(message = "Data zakończenia jest wymagana")
        Instant endDate,

        UUID placeId,

        Set<UUID> categoryIds,

        List<@Valid RequirementRequest> requirements
) {
    public record RequirementRequest(
            @NotNull(message = "Typ wymagania jest wymagany") RequirementType type,
            @Size(max = 200) String value
    ) {
    }

    public EventData toEventData() {
        return new EventData(
                name,
                description,
                agenda,
                limit,
                startDate,
                endDate,
                placeId,
                categoryIds == null ? Set.of() : categoryIds,
                requirements == null ? List.of() : requirements.stream()
                        .map(r -> new EventData.RequirementData(r.type(), r.value()))
                        .toList()
        );
    }
}