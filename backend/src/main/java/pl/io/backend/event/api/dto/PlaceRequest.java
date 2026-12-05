package pl.io.backend.event.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlaceRequest(
        @NotBlank(message = "Nazwa miejsca jest wymagana") @Size(max = 200) String name,
        String description,
        @Size(max = 300) String address
) {
}