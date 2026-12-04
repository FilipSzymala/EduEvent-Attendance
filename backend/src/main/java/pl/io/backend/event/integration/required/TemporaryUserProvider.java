package pl.io.backend.event.integration.required;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TemporaryUserProvider implements UserProvider {

    public static final UUID ADMIN_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Override
    public boolean hasRole(UUID userId, String role) {
        if (userId == null) {
            return false;
        }
        if (ADMIN_ID.equals(userId)) {
            return ADMIN.equals(role) || ORGANIZER.equals(role);
        }
        return ORGANIZER.equals(role);
    }
}
