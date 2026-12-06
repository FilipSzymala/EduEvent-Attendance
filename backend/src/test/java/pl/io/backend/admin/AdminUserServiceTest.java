package pl.io.backend.admin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.io.backend.admin.services.AdminUserService;
import pl.io.backend.users.api.UserInfo;
import pl.io.backend.users.exceptions.ResourceNotFound;
import pl.io.backend.users.services.UserService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserService userFacade;

    @InjectMocks
    private AdminUserService service;

    private UserInfo createUser(UUID id) {
        return new UserInfo(
                id,
                "Kiler1997",
                "Jerzy",
                "Kiler",
                "participant"
        );
    }

    @Test
    void returnsAllUsers() {
        List<UserInfo> users = List.of(
                new UserInfo(UUID.randomUUID(), "Ryba", "Jerzy", "Ryba", "admin"),
                new UserInfo(UUID.randomUUID(), "Siara", "Stefan", "Siarzewski", "organizer"),
                new UserInfo(UUID.randomUUID(), "Kiler1997", "Jerzy", "Kiler", "participant")
        );
        when(userFacade.getUsers()).thenReturn(users);

        var result = service.getUsers();

        assertThat(result).containsExactlyElementsOf(users);
        verify(userFacade).getUsers();
    }

    @Test
    void returnsEmptyListWhenNoUsersExist() {
        when(userFacade.getUsers()).thenReturn(List.of());

        var result = service.getUsers();

        assertThat(result).isEmpty();
        verify(userFacade).getUsers();
    }

    @Test
    void returnsUserById() {
        UUID id = UUID.randomUUID();
        UserInfo user = createUser(id);
        when(userFacade.findUser(id)).thenReturn(Optional.of(user));

        var result = service.getUserById(id);

        assertThat(result).isSameAs(user);
        verify(userFacade).findUser(id);
    }

    @Test
    void throwsExceptionWhenUserDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(userFacade.findUser(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUserById(id))
                .isInstanceOf(ResourceNotFound.class)
                .hasMessage("User not found");
        verify(userFacade).findUser(id);
    }

    @Test
    void activatesUser() {
        UUID id = UUID.randomUUID();

        service.activateUser(id);

        verify(userFacade).activate(id);
    }

    @Test
    void deactivatesUser() {
        UUID id = UUID.randomUUID();

        service.deactivateUser(id);

        verify(userFacade).deactivate(id);
    }
}
