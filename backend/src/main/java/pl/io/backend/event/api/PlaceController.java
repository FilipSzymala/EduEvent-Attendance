package pl.io.backend.event.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.io.backend.event.api.dto.PlaceRequest;
import pl.io.backend.event.api.dto.PlaceResponse;
import pl.io.backend.event.service.PlaceService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/places")
public class PlaceController {

    private final PlaceService placeService;

    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }

    @GetMapping
    public List<PlaceResponse> list() {
        return placeService.getPlaces().stream().map(PlaceResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlaceResponse create(@RequestHeader(value = CurrentUser.HEADER, required = false) UUID userId,
                                @Valid @RequestBody PlaceRequest request) {
        return PlaceResponse.from(
                placeService.createPlace(userId, request.name(), request.description(), request.address()));
    }
}