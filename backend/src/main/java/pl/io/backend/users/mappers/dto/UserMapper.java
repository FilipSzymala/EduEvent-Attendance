package pl.io.backend.users.mappers.dto;

import pl.io.backend.users.dto.users.CreateUserRequest;
import pl.io.backend.users.dto.users.UserResponse;
import pl.io.backend.users.models.User;

public class UserMapper {
    public static UserResponse toDTO(User user) {
        return new UserResponse(user.getId(), user.type(), user.getUsername(), user.getFirstName(), user.getLastName(), user.getEmail());
    }
}
