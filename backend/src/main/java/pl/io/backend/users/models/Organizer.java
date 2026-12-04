package pl.io.backend.users.models;

import java.util.UUID;

public class Organizer extends User{
    public Organizer(UUID id, boolean active, String username, String firstName, String lastName, String email, String passwordHash) {
        super(id, active, username, firstName, lastName, email, passwordHash);
    }

    public Organizer(String username, String firstName, String lastName, String email, String passwordHash) {
        super(username, firstName, lastName, email, passwordHash);
    }

    @Override
    public String type() {
        return "organizer";
    }
}
