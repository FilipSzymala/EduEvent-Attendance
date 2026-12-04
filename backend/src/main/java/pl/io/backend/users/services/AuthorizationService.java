package pl.io.backend.users.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.io.backend.users.api.AuthorizationProvider;
import pl.io.backend.users.api.UserProvider;
import pl.io.backend.users.api.UserInfo;
import pl.io.backend.users.dto.auth.SignUpRequest;
import pl.io.backend.users.dto.users.CreateUserRequest;
import pl.io.backend.users.exceptions.BadRequest;
import pl.io.backend.users.mappers.entity.UserMapper;
import pl.io.backend.users.models.Admin;
import pl.io.backend.users.models.Organizer;
import pl.io.backend.users.models.Participant;
import pl.io.backend.users.models.User;
import pl.io.backend.users.repositories.UserRepository;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthorizationService implements AuthorizationProvider {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    UserProvider userProvider;

    @Autowired
    UserRepository userRepository;

    @Override
    public Optional<UserInfo> getCurrentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof User user)) {
            return Optional.empty();
        }

        return userProvider.findUser(user.getId());
    }

    @Override
    public boolean isAuthenticated() {
        return getCurrentUser().isPresent();
    }

    @Override
    public boolean hasRole(String role) {
        return getCurrentUser()
            .map(user -> user.role().toUpperCase(Locale.ROOT)
                .equals(role.toUpperCase(Locale.ROOT))).orElse(false);
    }

    public User signup(SignUpRequest signUpRequest) {
        String hash = passwordEncoder.encode(signUpRequest.password);

        return UserMapper.toModel(
                userRepository.save(UserMapper.toEntity(new Participant(signUpRequest.username, signUpRequest.firstName, signUpRequest.lastName, signUpRequest.email, hash)))
        );
    }
}