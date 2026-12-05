package pl.io.backend.users.mappers.entity;

import pl.io.backend.users.entities.AdminEnt;
import pl.io.backend.users.entities.OrganizerEnt;
import pl.io.backend.users.entities.ParticipantEnt;
import pl.io.backend.users.entities.UserEnt;
import pl.io.backend.users.models.Admin;
import pl.io.backend.users.models.Organizer;
import pl.io.backend.users.models.Participant;
import pl.io.backend.users.models.User;

public class UserMapper {
    public static User toModel(UserEnt user) {
        return switch (user) {
            case AdminEnt a -> new Admin(a.getId(), a.getActive(), a.getUsername(), a.getFirstName(), a.getLastName(), a.getEmail(), a.getPasswordHash());
            case OrganizerEnt a -> new Organizer(a.getId(), a.getActive(), a.getUsername(), a.getFirstName(), a.getLastName(), a.getEmail(), a.getPasswordHash());
            case ParticipantEnt a -> new Participant(a.getId(), a.getActive(), a.getUsername(), a.getFirstName(), a.getLastName(), a.getEmail(), a.getPasswordHash());
            default -> throw new IllegalArgumentException("Unknown type " + user.getClass());
        };
    }

    public static UserEnt toEntity(User user) {
        return switch (user) {
            case Admin a -> new AdminEnt(a.getUsername(), a.getFirstName(), a.getLastName(), a.getEmail(), a.getPassword());
            case Organizer a -> new OrganizerEnt(a.getUsername(), a.getFirstName(), a.getLastName(), a.getEmail(), a.getPassword());
            case Participant a -> new ParticipantEnt(a.getUsername(), a.getFirstName(), a.getLastName(), a.getEmail(), a.getPassword());
            default -> throw new IllegalArgumentException("Unknown type " + user.getClass());
        };
    }
}
