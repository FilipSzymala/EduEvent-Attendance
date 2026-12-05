package pl.io.backend.users.models;

import java.util.UUID;

public class Admin extends User {
    public Admin(UUID id, boolean active, String username, String firstName, String lastName, String email, String passwordHash) {
        super(id, active, username, firstName, lastName, email, passwordHash);
    }

    public Admin(String username, String firstName, String lastName, String email, String passwordHash) {
        super(username, firstName, lastName, email, passwordHash);
    }

    @Override
    public String type() {
        return "admin";
    }
}
