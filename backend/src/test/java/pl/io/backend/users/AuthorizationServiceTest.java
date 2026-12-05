package pl.io.backend.users;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.io.backend.users.api.UserInfo;
import pl.io.backend.users.api.UserProvider;
import pl.io.backend.users.dto.auth.SignUpRequest;
import pl.io.backend.users.entities.ParticipantEnt;
import pl.io.backend.users.entities.UserEnt;
import pl.io.backend.users.models.Participant;
import pl.io.backend.users.repositories.UserRepository;
import pl.io.backend.users.services.AuthorizationService;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthorizationServiceTest {

    @Mock
    private UserProvider userProvider;

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthorizationService service;

    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateUser() {
        Participant user = new Participant(
                userId,
                true,
                "Siara",
                "Stefan",
                "Siarzewski",
                "memoryfindsiara@example.com",
                "password"
        );

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        user.getAuthorities()
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(userProvider.findUser(userId)).thenReturn(Optional.of(new UserInfo(
                        userId,
                        "Siara",
                        "Stefan",
                        "Siarzewski",
                        "participant"
                )));
    }

    @Test
    void guestIsNotAuthenticated() {
        assertThat(service.isAuthenticated()).isFalse();
        assertThat(service.getCurrentUser()).isEmpty();
    }

    @Test
    void guestHasNoAdminRole() {
        assertThat(service.hasRole("ADMIN")).isFalse();
    }

    @Test
    void returnsCurrentUser() {
        authenticateUser();

        assertThat(service.getCurrentUser()).isPresent().hasValueSatisfying(
                        user -> assertThat(user.id()).isEqualTo(userId));
    }

    @Test
    void recognizesAuthenticatedUser() {
        authenticateUser();
        assertThat(service.isAuthenticated()).isTrue();
    }

    @Test
    void recognizesCorrectRole() {
        authenticateUser();
        assertThat(service.hasRole("PARTICIPANT")).isTrue();
    }

    @Test
    void participantDoesNotHaveAdminRole() {
        authenticateUser();
        assertThat(service.hasRole("ADMIN")).isFalse();
    }

    @Test
    void signupCreatesParticipant() {
        SignUpRequest request = new SignUpRequest();

        request.username = "Siara";
        request.firstName = "Stefan";
        request.lastName = "Siarzewski";
        request.email = "memoryfindsiara@example.com";
        request.password = "Test1234";

        when(passwordEncoder.encode(request.password)).thenReturn("password");

        when(repository.save(any(UserEnt.class))).thenAnswer(i -> i.getArgument(0));

        var user = service.signup(request);

        assertThat(user).isInstanceOf(Participant.class);

        verify(repository).save(argThat(entity ->
                entity instanceof ParticipantEnt && entity.getPasswordHash().equals("password")
        ));
    }
}