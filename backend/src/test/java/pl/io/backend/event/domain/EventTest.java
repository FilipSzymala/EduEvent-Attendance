package pl.io.backend.event.domain;

import org.junit.jupiter.api.Test;
import pl.io.backend.event.domain.enums.EventStatus;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EventTest {

    static final UUID OWNER = UUID.randomUUID();

    @Test
    void publishedEventIsEditable() {
        assertThat(event(EventStatus.PUBLISHED, Duration.ofDays(1)).isEditable()).isTrue();
    }

    @Test
    void endedArchivedAndCancelledEventsAreNotEditable() {
        assertThat(event(EventStatus.ENDED, Duration.ofDays(1)).isEditable()).isFalse();
        assertThat(event(EventStatus.ARCHIVED, Duration.ofDays(1)).isEditable()).isFalse();
        assertThat(event(EventStatus.CANCELLED, Duration.ofDays(1)).isEditable()).isFalse();
    }

    @Test
    void eventCanBeDeletedBeforeItsEnd() {
        assertThat(event(EventStatus.IN_PROGRESS, Duration.ofHours(1)).isDeletable()).isTrue();
    }

    @Test
    void eventCannotBeDeletedAfterItsEnd() {
        assertThat(event(EventStatus.PUBLISHED, Duration.ofHours(-1)).isDeletable()).isFalse();
        assertThat(event(EventStatus.ENDED, Duration.ofDays(1)).isDeletable()).isFalse();
    }

    private Event event(EventStatus status, Duration endsIn) {
        Instant end = Instant.now().plus(endsIn);
        return new Event("Test", 10, end.minus(Duration.ofHours(2)), end, OWNER, status);
    }
}