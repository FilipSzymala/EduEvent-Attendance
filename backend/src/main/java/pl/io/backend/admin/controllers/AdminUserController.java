package pl.io.backend.admin.controllers;

import org.springframework.web.bind.annotation.*;
import pl.io.backend.admin.services.AdminUserService;
import pl.io.backend.users.api.UserInfo;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/users")
public class AdminUserController {
    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService service) {
        this.adminUserService = service;
    }

    @GetMapping
    public List<UserInfo> getUsers() {
        return adminUserService.getUsers();
    }

    @GetMapping("/{id}")
    public UserInfo getUserById(@PathVariable("id") UUID id) {
        return adminUserService.getUserById(id);
    }

    //TODO: Not implemented in User module, opted for (de)activation
//    @PutMapping("/{id}")
//    public void updateUser(@PathVariable("id") UUID id, User user) {
//        adminUserService.updateUser(id, user);
//    }

    @PatchMapping ("/{id}/activate")
    public void activateUser(@PathVariable("id") UUID id) { adminUserService.activateUser(id); }

    @PatchMapping("/{id}/deactivate")
    public void deactivateUser(@PathVariable("id") UUID id) { adminUserService.deactivateUser(id); }
}
