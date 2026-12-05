package pl.io.backend.notifications.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import pl.io.backend.notifications.model.Notification;
import pl.io.backend.notifications.model.NotificationType;

@Testcontainers
@SpringBootTest(classes = NotificationRepositoryTest.TestApplication.class)
@Transactional
class NotificationRepositoryTest {
    private static final UUID EVENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000007");
    private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000012");
    private static final UUID OTHER_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000099");

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private NotificationRepository notificationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Test
    void persistsNewNotificationAndMergesExistingNotification() {
        Notification created = notificationRepository.save(newNotification(USER_ID, LocalDateTime.of(2026, 1, 1, 10, 0)));

        assertThat(created.getId()).isNotNull();

        entityManager.flush();
        entityManager.clear();

        Notification detached = newNotification(USER_ID, LocalDateTime.of(2026, 1, 1, 10, 0));
        detached.setId(created.getId());
        detached.setTitle("Zaktualizowany tytuł");
        notificationRepository.save(detached);
        entityManager.flush();
        entityManager.clear();

        assertThat(notificationRepository.findById(created.getId()))
                .get()
                .extracting(Notification::getTitle)
                .isEqualTo("Zaktualizowany tytuł");
    }

    @Test
    void findsAllUsersNotificationsOrderedByCreationTimeDescending() {
        Notification older = notificationRepository.save(
                newNotification(USER_ID, LocalDateTime.of(2026, 1, 1, 10, 0)));
        Notification newestForOtherUser = notificationRepository.save(
                newNotification(OTHER_USER_ID, LocalDateTime.of(2026, 1, 3, 10, 0)));
        Notification newer = notificationRepository.save(
                newNotification(USER_ID, LocalDateTime.of(2026, 1, 2, 10, 0)));
        entityManager.flush();
        entityManager.clear();

        List<Notification> notifications = notificationRepository.findAllOrderByCreatedAtDesc();

        assertThat(notifications).extracting(Notification::getId)
                .containsExactly(newestForOtherUser.getId(), newer.getId(), older.getId());
    }

    @Test
    void findsNotificationByIdRegardlessOfUser() {
        Notification ownNotification = notificationRepository.save(
                newNotification(USER_ID, LocalDateTime.of(2026, 1, 1, 10, 0)));
        Notification otherUsersNotification = notificationRepository.save(
                newNotification(OTHER_USER_ID, LocalDateTime.of(2026, 1, 2, 10, 0)));
        entityManager.flush();
        entityManager.clear();

        assertThat(notificationRepository.findById(ownNotification.getId()))
                .get()
                .extracting(Notification::getId)
                .isEqualTo(ownNotification.getId());
        assertThat(notificationRepository.findById(otherUsersNotification.getId()))
                .get()
                .extracting(Notification::getUserId)
                .isEqualTo(OTHER_USER_ID);
        assertThat(notificationRepository.findById(UUID.fromString("00000000-0000-0000-0000-000000000404")))
                .isEmpty();
    }

    private Notification newNotification(UUID userId, LocalDateTime createdAt) {
        Notification notification = new Notification();
        notification.setEventId(EVENT_ID);
        notification.setUserId(userId);
        notification.setType(NotificationType.EVENT_CANCELLED);
        notification.setTitle("Test");
        notification.setMessage("Test message");
        notification.setCreatedAt(createdAt);
        return notification;
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "pl.io.backend.notifications.model")
    @ComponentScan(basePackages = "pl.io.backend.notifications.repository")
    static class TestApplication {
    }
}