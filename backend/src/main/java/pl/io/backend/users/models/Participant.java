package pl.io.backend.users.models;

import java.util.UUID;

public class Participant extends User {
    public Participant(UUID id, boolean active,  String username, String firstName, String lastName, String email, String passwordHash) {
        super(id, active, username, firstName, lastName, email, passwordHash);
    }

    public Participant(String username, String firstName, String lastName, String email, String passwordHash) {
        super(username, firstName, lastName, email, passwordHash);
    }

    @Override
    public String type() {
        return "participant";
    }
}
