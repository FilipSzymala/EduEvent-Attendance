package pl.io.backend.users.api;

import java.util.UUID;

public record UserInfo(
        UUID id,
        String username,
        String firstName,
        String lastName,
        String role
) {}