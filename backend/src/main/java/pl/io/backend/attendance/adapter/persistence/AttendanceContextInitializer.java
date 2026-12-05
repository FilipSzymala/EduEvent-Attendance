package pl.io.backend.attendance.adapter.persistence;

import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.attendance.adapter.persistence.mapper.AttendanceEntityMapper;
import pl.io.backend.attendance.adapter.persistence.repository.AttendanceRepository;
import pl.io.backend.attendance.domain.Attendance;

/** A unique-key race must roll back only this transaction, not the caller's attendance changes. */
@Component
public class AttendanceContextInitializer {
    private final AttendanceRepository contexts;
    private final AttendanceEntityMapper mapper;

    public AttendanceContextInitializer(AttendanceRepository contexts, AttendanceEntityMapper mapper) {
        this.contexts = contexts;
        this.mapper = mapper;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Attendance initialize(UUID eventId) {
        return mapper.toDomain(contexts.findByEventId(eventId)
                .orElseGet(() -> contexts.saveAndFlush(mapper.createContextEntity(eventId))));
    }
}
