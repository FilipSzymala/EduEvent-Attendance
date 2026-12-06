package pl.io.backend.admin.services;

import org.springframework.stereotype.Service;
import pl.io.backend.event.domain.Event;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.service.EventQueryService;
import pl.io.backend.event.service.EventService;


import java.util.List;
import java.util.UUID;

@Service
public class AdminEventService {
    private final EventQueryService eventFacade;

    public AdminEventService(EventQueryService eventFacade) {
        this.eventFacade = eventFacade;
    }

    public List<EventInfo> getEvents() {
        return eventFacade.getEvents(null);
    }

    public EventInfo getEventById(UUID id) {
        return eventFacade.getEvent(id);
    }

}
