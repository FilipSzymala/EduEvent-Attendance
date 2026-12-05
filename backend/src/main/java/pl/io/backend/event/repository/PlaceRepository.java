package pl.io.backend.event.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.io.backend.event.domain.Place;
import java.util.UUID;

public interface PlaceRepository extends JpaRepository<Place, UUID> {
}