package pl.io.backend.event.repository;

import org.springframework.data.jpa.domain.Specification;
import pl.io.backend.event.domain.Event;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventFilter;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public final class EventSpecifications {

    private EventSpecifications() {
    }

    public static Specification<Event> matching(EventFilter filter) {
        List<Specification<Event>> conditions = new ArrayList<>();

        if (filter.text() != null && !filter.text().isBlank()) {
            String pattern = "%" + filter.text().trim().toLowerCase() + "%";
            conditions.add((root, query, cb) -> cb.like(cb.lower(root.get("name")), pattern));
        }
        if (filter.from() != null) {
            conditions.add((root, query, cb) -> cb.greaterThan(root.get("endDate"), filter.from()));
        }
        if (filter.to() != null) {
            conditions.add((root, query, cb) -> cb.lessThan(root.get("startDate"), filter.to()));
        }
        if (filter.categoryId() != null) {
            conditions.add((root, query, cb) -> cb.isMember(filter.categoryId(), root.get("categoryIds")));
        }
        if (filter.ownerId() != null) {
            conditions.add((root, query, cb) -> cb.equal(root.get("ownerId"), filter.ownerId()));
        }
        if (filter.placeId() != null) {
            conditions.add((root, query, cb) -> cb.equal(root.get("place").get("id"), filter.placeId()));
        }

        var statuses = filter.statuses() == null || filter.statuses().isEmpty()
                ? EnumSet.complementOf(EnumSet.of(EventStatus.DRAFT))
                : filter.statuses();
        conditions.add((root, query, cb) -> root.get("status").in(statuses));

        return Specification.allOf(conditions);
    }
}