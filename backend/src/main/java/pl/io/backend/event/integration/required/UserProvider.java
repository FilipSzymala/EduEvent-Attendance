package pl.io.backend.event.integration.required;

import java.util.UUID;

public interface UserProvider {

    String ORGANIZER = "ORGANIZER";
    String ADMIN = "ADMIN";

    boolean hasRole(UUID userId, String role);
}