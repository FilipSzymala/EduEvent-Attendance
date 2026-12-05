package pl.io.backend.users.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserProvider {
    Optional<UserInfo> findUser(UUID id);
    boolean exists(UUID id);
    List<UserInfo> getUsers();
}