package pl.io.notifications.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pl.io.notifications.model.Notification;

@Repository
public class NotificationRepository {
    @PersistenceContext
    private EntityManager entityManager;

    public Notification save(Notification notification) {
        if (notification.getId() == 0) {
            entityManager.persist(notification);
            return notification;
        }
        return entityManager.merge(notification);
    }

    public Optional<Notification> findById(int id) {
        return Optional.ofNullable(entityManager.find(Notification.class, id));
    }

    public List<Notification> findByUserIdOrderByCreatedAtDesc(int userId) {
        return entityManager
                .createQuery("SELECT n FROM Notification n WHERE n.userId = :userId ORDER BY n.createdAt DESC",
                        Notification.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
