package pl.io.backend.users.entities;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@Access(AccessType.FIELD)
@DiscriminatorValue("organizer")
public class OrganizerEnt extends UserEnt{
    public OrganizerEnt(String username, String firstName, String lastName, String email, String passwordHash) {
        super(username, firstName, lastName, email, passwordHash);
    }

    public OrganizerEnt() {

    }
}
