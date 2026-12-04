package pl.io.backend.users;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.io.backend.users.dto.users.CreateUserRequest;
import pl.io.backend.users.entities.UserEnt;
import pl.io.backend.users.exceptions.BadRequest;
import pl.io.backend.users.exceptions.ResourceNotFound;
import pl.io.backend.users.repositories.UserRepository;
import pl.io.backend.users.services.UserService;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService service;


    private CreateUserRequest createRequest(String type) {
        CreateUserRequest request = new CreateUserRequest();

        request.username = "Kiler1997";
        request.type = type;
        request.firstName = "Jerzy";
        request.lastName = "Kiler";
        request.email = "kiler@example.com";
        request.password = "Test1234";

        return request;
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "admin", "organizer", "participant"
    })
    void createsUserWithCorrectRole(String type) {
        when(passwordEncoder.encode("Test1234")).thenReturn("password");

        when(repository.save(any(UserEnt.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.save(createRequest(type));

        assertThat(result.type()).isEqualTo(type);
        assertThat(result.getUsername()).isEqualTo("Kiler1997");

        verify(repository).save(argThat(
                user -> user.getPasswordHash().equals("password")
        ));
    }

    @Test
    void rejectsInvalidUserType() {
        assertThatThrownBy(() -> service.save(createRequest("invalid"))).isInstanceOf(BadRequest.class);
        verify(repository, never()).save(any());
    }

    @Test
    void throwsExceptionWhenUserDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(ResourceNotFound.class);
    }

    @Test
    void activatesUser() {
        UUID id = UUID.randomUUID();
        when(repository.updateActive(id, true)).thenReturn(1);
        service.activate(id);
        verify(repository).updateActive(id, true);
    }

    @Test
    void deactivatesUser() {
        UUID id = UUID.randomUUID();
        when(repository.updateActive(id, false)).thenReturn(1);
        service.deactivate(id);
        verify(repository).updateActive(id, false);
    }

    @Test
    void returnsEmptyWhenUserDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThat(service.findUser(id)).isEmpty();
    }

    @Test
    void checksIfUserExists() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);
        assertThat(service.exists(id)).isTrue();
    }
}