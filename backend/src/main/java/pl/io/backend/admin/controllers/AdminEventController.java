package pl.io.backend.admin.controllers;

import org.springframework.web.bind.annotation.*;
import pl.io.backend.admin.services.AdminEventService;
import pl.io.backend.event.domain.Event;
import pl.io.backend.event.integration.provided.EventInfo;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/event")
public class AdminEventController {
    private final AdminEventService adminEventService;

    public AdminEventController(AdminEventService service) {
        this.adminEventService = service;
    }

    @GetMapping
    public List<EventInfo> getEvents() {
        return adminEventService.getEvents();
    }

    @GetMapping("/{id}")
    public EventInfo getEventById(@PathVariable("id") UUID id) {
        return adminEventService.getEventById(id);
    }

}
