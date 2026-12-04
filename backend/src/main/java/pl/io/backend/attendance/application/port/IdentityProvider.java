package pl.io.backend.attendance.application.port;

import pl.io.backend.attendance.application.port.model.Actor;

public interface IdentityProvider {
    Actor currentActor();
}
