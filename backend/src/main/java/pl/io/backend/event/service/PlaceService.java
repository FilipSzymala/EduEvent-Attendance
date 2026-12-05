package pl.io.backend.event.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.event.domain.Place;
import pl.io.backend.event.integration.required.UserProvider;
import pl.io.backend.event.repository.PlaceRepository;
import pl.io.backend.event.service.exception.EventAccessDeniedException;
import pl.io.backend.event.service.exception.EventValidationException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PlaceService {

    private final PlaceRepository placeRepository;
    private final UserProvider userProvider;

    public PlaceService(PlaceRepository placeRepository, UserProvider userProvider) {
        this.placeRepository = placeRepository;
        this.userProvider = userProvider;
    }

    @Transactional(readOnly = true)
    public List<Place> getPlaces() {
        return placeRepository.findAll(Sort.by("name"));
    }

    public Place createPlace(UUID userId, String name, String description, String address) {
        if (!userProvider.hasRole(userId, UserProvider.ORGANIZER)
                && !userProvider.hasRole(userId, UserProvider.ADMIN)) {
            throw new EventAccessDeniedException("Tylko organizator lub administrator może dodawać miejsca");
        }
        if (name == null || name.isBlank()) {
            throw new EventValidationException("Nazwa miejsca jest wymagana");
        }
        return placeRepository.save(new Place(name, description, address));
    }
}