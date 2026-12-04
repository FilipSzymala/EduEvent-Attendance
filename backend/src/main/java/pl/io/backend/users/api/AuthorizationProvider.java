package pl.io.backend.users.api;

import java.util.Optional;

public interface AuthorizationProvider {
    Optional<UserInfo> getCurrentUser();
    boolean isAuthenticated();
    boolean hasRole(String role);
}