package pl.io.backend.attendance.application.port;

import org.springframework.stereotype.Component;
import pl.io.backend.attendance.application.AttendanceException;
import pl.io.backend.attendance.application.port.IdentityProvider;
import pl.io.backend.attendance.application.port.model.Actor;
import pl.io.backend.attendance.application.port.model.Role;
import pl.io.backend.users.api.AuthorizationProvider;
import pl.io.backend.users.api.UserInfo;

import static pl.io.backend.attendance.application.AttendanceException.Kind.FORBIDDEN;
import static pl.io.backend.attendance.application.AttendanceException.Kind.UNAUTHENTICATED;

@Component
public class UserIdentityProvider implements IdentityProvider {

    private final AuthorizationProvider authorization;

    public UserIdentityProvider(AuthorizationProvider authorization) {
        this.authorization = authorization;
    }

    @Override
    public Actor currentActor() {
        UserInfo user = authorization.getCurrentUser()
                .orElseThrow(() -> new AttendanceException(
                        UNAUTHENTICATED, "AUTHENTICATION_REQUIRED",
                        "Authentication required"));

        Role role = switch (user.role()) {
            case "participant" -> Role.USER;
            case "organizer"   -> Role.ORGANIZER;
            case "admin"       -> Role.ADMIN;
            case null, default -> throw new AttendanceException(
                    FORBIDDEN, "UNSUPPORTED_ROLE",
                    "User role is not supported by attendance");
        };

        return new Actor(user.id(), role);
    }
}