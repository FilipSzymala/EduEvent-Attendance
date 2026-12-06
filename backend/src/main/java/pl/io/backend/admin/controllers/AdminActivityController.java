package pl.io.backend.admin.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.io.backend.admin.dto.OrganizerActivity;
import pl.io.backend.admin.dto.UserActivity;
import pl.io.backend.admin.services.AdminActivityService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/activity")
public class AdminActivityController {
    private final AdminActivityService adminActivityService;

    public AdminActivityController(AdminActivityService service) {
        this.adminActivityService = service;
    }

    @GetMapping("/user/{id}")
    public UserActivity getUserActivity(@PathVariable UUID id) {
        return adminActivityService.getUserActivity(id);
    }

    @GetMapping("/organizers")
    public List<OrganizerActivity> getOrganizersActivity() {
        return adminActivityService.getOrganizersActivity();
    }

}

