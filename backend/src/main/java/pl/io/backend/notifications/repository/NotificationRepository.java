package pl.io.backend.notifications.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pl.io.backend.notifications.model.Notification;

@Repository
public class NotificationRepository {
    @PersistenceContext
    private EntityManager entityManager;

    public Notification save(Notification notification) {
        if (notification.getId() == null) {
            entityManager.persist(notification);
            return notification;
        }
        return entityManager.merge(notification);
    }

    public List<Notification> findAllOrderByCreatedAtDesc() {
        return entityManager
                .createQuery("SELECT n FROM Notification n ORDER BY n.createdAt DESC", Notification.class)
                .getResultList();
    }

    public Optional<Notification> findById(UUID id) {
        return entityManager
                .createQuery("SELECT n FROM Notification n WHERE n.id = :id", Notification.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }
}