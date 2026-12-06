package pl.io.backend.admin.services;

import org.springframework.stereotype.Service;
import pl.io.backend.users.api.UserInfo;
import pl.io.backend.users.exceptions.ResourceNotFound;
import pl.io.backend.users.services.UserService;


import java.util.List;
import java.util.UUID;

@Service
public class AdminUserService {
    private final UserService userFacade;

    public AdminUserService(UserService userFacade) {
        this.userFacade = userFacade;
    }

    public List<UserInfo> getUsers() {
        return userFacade.getUsers();
    }

    public UserInfo getUserById(UUID id) {
        return userFacade.findUser(id).orElseThrow(() -> new ResourceNotFound("User not found"));
    }

    //TODO: Not implemented in User module, opted for (de)activation
//    public void updateUser(UUID id, User user) {
//        userFacade.updateUser(id, user);
//    }

    public void activateUser(UUID id) {
        userFacade.activate(id);
    }

    public void deactivateUser(UUID id) {
        userFacade.deactivate(id);
    }

}
