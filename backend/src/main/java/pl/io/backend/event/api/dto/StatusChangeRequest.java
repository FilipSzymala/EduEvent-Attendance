package pl.io.backend.event.api.dto;

import jakarta.validation.constraints.NotNull;
import pl.io.backend.event.domain.enums.EventStatus;

public record StatusChangeRequest(
        @NotNull(message = "Status jest wymagany") EventStatus status
) {
}