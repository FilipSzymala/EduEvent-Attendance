package pl.io.backend.reservation.dto;

import java.util.UUID;

public record EventOccupancyStats (
        UUID eventId,
        int participantLimit,
        int mainListCount,
        int availableSlotsCount,
        int waitingListLength
){
}
