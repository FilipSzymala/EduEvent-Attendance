package pl.io.backend.registration.dto;

import java.util.UUID;

public record EventOccupancyStats (
        UUID eventId,
        int participantLimit,
        int mainListCount,
        int availableSlotsCount,
        int waitingListLength
){
}
