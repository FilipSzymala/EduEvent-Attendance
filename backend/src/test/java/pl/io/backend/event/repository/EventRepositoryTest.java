package pl.io.backend.event.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.event.domain.Event;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.domain.Place;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.UUID;

@SpringBootTest
@Transactional
class EventRepositoryTest {

    static final UUID OWNER = UUID.randomUUID();
    static final UUID OTHER = UUID.randomUUID();

    @Autowired
    EventRepository eventRepository;

    @Autowired
    PlaceRepository placeRepository;

    @Test
    void writeAndReadEvent() {
        Place place = placeRepository.save(new Place("F10", "Audytorium", "ul. Wólczańska 213/215"));

        Instant start = Instant.now().plus(Duration.ofDays(7));
        Event event = new Event("Wykład o Inżynierii Oprogramowania", 50, start, start.plus(Duration.ofHours(2)),
                OWNER, EventStatus.DRAFT);
        event.setPlace(place);

        Event saved = eventRepository.save(event);

        assertThat(eventRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void findOnlyOwnersEvents() {
        Instant start = Instant.now().plus(Duration.ofDays(1));
        eventRepository.save(new Event("Owner", 10, start, start.plusSeconds(3600), OWNER, EventStatus.DRAFT));
        eventRepository.save(new Event("Other", 10, start, start.plusSeconds(3600), OTHER, EventStatus.DRAFT));

        List<Event> owner = eventRepository.findByOwnerIdOrderByStartDateAsc(OWNER);

        assertThat(owner).extracting(Event::getName).containsExactly("Owner");
    }
}