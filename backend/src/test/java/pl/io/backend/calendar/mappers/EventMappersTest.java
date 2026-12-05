package pl.io.backend.calendar.mappers;

import org.junit.jupiter.api.Test;
import pl.io.backend.calendar.config.CalendarConfig;
import pl.io.backend.calendar.dto.CalendarTileDto;
import pl.io.backend.calendar.dto.EventPreviewDto;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventInfo;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EventMappersTest {

    @Test
    void toCalendarTileMapsAllFieldsAndConvertsDatesToPolandZone() {
        EventInfo eventInfo = sampleEvent();

        CalendarTileDto tile = EventMappers.toCalendarTile(eventInfo, 42);

        assertThat(tile.eventId()).isEqualTo(eventInfo.id());
        assertThat(tile.name()).isEqualTo("Wykład o bazach danych");
        assertThat(tile.startDate().getZone()).isEqualTo(CalendarConfig.POLAND_ZONE);
        assertThat(tile.startDate().getHour()).isEqualTo(10);
        assertThat(tile.endDate().getZone()).isEqualTo(CalendarConfig.POLAND_ZONE);
        assertThat(tile.endDate().getHour()).isEqualTo(12);
        assertThat(tile.placeName()).isEqualTo("Aula B1");
        assertThat(tile.status()).isEqualTo(EventStatus.REGISTRATION_OPEN);
        assertThat(tile.availableSeats()).isEqualTo(42);
    }

    @Test
    void toEventPreviewDtoMapsAllFieldsAndBuildsDetailsUrl() {
        EventInfo eventInfo = sampleEvent();

        EventPreviewDto preview = EventMappers.toEventPreviewDto(eventInfo, 42);

        assertThat(preview.eventId()).isEqualTo(eventInfo.id());
        assertThat(preview.name()).isEqualTo("Wykład o bazach danych");
        assertThat(preview.description()).isEqualTo("Szczegółowy opis wykładu");
        assertThat(preview.startDate().getZone()).isEqualTo(CalendarConfig.POLAND_ZONE);
        assertThat(preview.startDate().getHour()).isEqualTo(10);
        assertThat(preview.endDate().getZone()).isEqualTo(CalendarConfig.POLAND_ZONE);
        assertThat(preview.endDate().getHour()).isEqualTo(12);
        assertThat(preview.placeName()).isEqualTo("Aula B1");
        assertThat(preview.placeAddress()).isEqualTo("ul. Politechniczna 1");
        assertThat(preview.status()).isEqualTo(EventStatus.REGISTRATION_OPEN);
        assertThat(preview.limit()).isEqualTo(100);
        assertThat(preview.availableSeats()).isEqualTo(42);
        assertThat(preview.detailsUrl()).isEqualTo("/api/events/" + eventInfo.id());
    }

    private EventInfo sampleEvent() {
        return new EventInfo(
                UUID.randomUUID(),
                "Wykład o bazach danych",
                "Szczegółowy opis wykładu",
                "Agenda",
                100,
                Instant.parse("2026-06-20T08:00:00Z"),
                Instant.parse("2026-06-20T10:00:00Z"),
                UUID.randomUUID(),
                EventStatus.REGISTRATION_OPEN,
                UUID.randomUUID(),
                "Aula B1",
                "ul. Politechniczna 1",
                Set.of(),
                List.of(),
                List.of()
        );
    }
}