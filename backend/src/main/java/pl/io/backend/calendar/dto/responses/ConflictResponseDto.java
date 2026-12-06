package pl.io.backend.calendar.dto.responses;

import pl.io.backend.calendar.dto.CalendarTileDto;

import java.util.List;

public record ConflictResponseDto(
        boolean hasConflict,
        List<CalendarTileDto> conflictingEvents
) {
}