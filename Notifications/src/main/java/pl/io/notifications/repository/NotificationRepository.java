package pl.io.notifications.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pl.io.notifications.model.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
}
