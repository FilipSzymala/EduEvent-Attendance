package pl.io.backend.users.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.io.backend.users.api.UserInfo;
import pl.io.backend.users.api.UserProvider;
import pl.io.backend.users.dto.users.CreateUserRequest;
import pl.io.backend.users.exceptions.BadRequest;
import pl.io.backend.users.exceptions.ResourceNotFound;
import pl.io.backend.users.mappers.entity.UserMapper;
import pl.io.backend.users.models.Admin;
import pl.io.backend.users.models.Organizer;
import pl.io.backend.users.models.Participant;
import pl.io.backend.users.models.User;
import pl.io.backend.users.repositories.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService implements UserProvider {

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    public User findById(UUID id) {
        return UserMapper.toModel(
                userRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFound("User not found")));
    }

    public User save(CreateUserRequest user) {

        String hash = passwordEncoder.encode(user.password);

        User reqUser = switch (user.type.toLowerCase()) {
            case "admin" -> new Admin(user.username, user.firstName, user.lastName, user.email, hash);
            case "organizer" -> new Organizer(user.username, user.firstName, user.lastName, user.email, hash);
            case "participant" -> new Participant(user.username, user.firstName, user.lastName, user.email, hash);
            default -> throw new BadRequest("Invalid user type");
        };

        return UserMapper.toModel(
                userRepository.save(UserMapper.toEntity(reqUser))
        );
    }

    public List<User> findAll() {
        return userRepository.findAll().stream().map(UserMapper::toModel).toList();
    }

    public void activate(UUID id) {
        userRepository.updateActive(id, true);
    }

    public void deactivate(UUID id) {
        userRepository.updateActive(id, false);
    }

    @Override
    public Optional<UserInfo> findUser(UUID id) {
        return userRepository.findById(id)
                .map(UserMapper::toModel)
                .map(UserService::toUserInfo);
    }

    @Override
    public boolean exists(UUID id) {
        return userRepository.existsById(id);
    }

    @Override
    public List<UserInfo> getUsers() {
        return findAll()
                .stream()
                .map(UserService::toUserInfo)
                .toList();
    }

    private static UserInfo toUserInfo(User user) {
        return new UserInfo(
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.type()
        );
    }
}
