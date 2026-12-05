package pl.io.backend.event.api.dto;

import pl.io.backend.event.domain.Place;

import java.util.UUID;

public record PlaceResponse(UUID id, String name, String description, String address) {

    public static PlaceResponse from(Place place) {
        return new PlaceResponse(place.getId(), place.getName(), place.getDescription(), place.getAddress());
    }
}