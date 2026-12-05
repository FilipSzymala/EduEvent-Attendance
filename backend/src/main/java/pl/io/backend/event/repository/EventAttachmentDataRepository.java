package pl.io.backend.event.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.io.backend.event.domain.EventAttachmentData;

import java.util.UUID;

public interface EventAttachmentDataRepository extends JpaRepository<EventAttachmentData, UUID> {
}