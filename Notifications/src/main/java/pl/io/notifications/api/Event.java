package pl.io.notifications.api;

import java.time.LocalDateTime;

// TODO: usunąć po pojawieniu się prawdziwego obiektu
public record Event(int id, int userId, String name, LocalDateTime dateTime) {
}
