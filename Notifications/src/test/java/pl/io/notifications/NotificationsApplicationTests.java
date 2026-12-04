package pl.io.notifications;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import pl.io.notifications.model.Notification;
import pl.io.notifications.model.NotificationType;
import pl.io.notifications.repository.NotificationRepository;
import pl.io.notifications.service.NotificationService;

@Testcontainers
@SpringBootTest
@Transactional
class NotificationsApplicationTests {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NotificationService notificationService;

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
    void connectsToPostgresContainer() {
        assertThat(jdbcTemplate.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
    }

    @Test
    void savesAndReadsNotificationFromDatabase() {
        Notification created = notificationService.sendNotification(
                7, 12, "registration_confirmed", "  Zapisano na wydarzenie.  ");

        assertThat(created.getId()).isPositive();
        assertThat(created.getCreatedAt()).isNotNull();
        assertThat(created.getType()).isEqualTo(NotificationType.REGISTRATION_CONFIRMED);
        assertThat(created.getMessage()).isEqualTo("Zapisano na wydarzenie.");

        entityManager.flush();
        entityManager.clear();

        Notification loaded = notificationService.getNotificationDetails(created.getId());

        assertThat(loaded.getEventId()).isEqualTo(7);
        assertThat(loaded.getUserId()).isEqualTo(12);
        assertThat(loaded.getTitle()).isEqualTo("Potwierdzenie zapisu na wydarzenie: Przykładowe wydarzenie #7");
        assertThat(loaded.isRead()).isTrue();

        entityManager.flush();
        entityManager.clear();
        assertThat(entityManager.find(Notification.class, created.getId()).isRead()).isTrue();
    }

    @Test
    void markAsReadPersistsReadState() {
        Notification created = notificationService.sendNotification(
                8, 13, "event_cancelled", "Wydarzenie odwołane.");
        entityManager.flush();
        entityManager.clear();

        notificationService.markAsRead(created.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(entityManager.find(Notification.class, created.getId()).isRead()).isTrue();
    }

    @Test
    void returnsNotificationsOrderedByCreationTimeDescending() {
        Notification older = notificationRepository.save(newNotification(
                LocalDateTime.of(2026, 1, 1, 10, 0)));
        Notification newer = notificationRepository.save(newNotification(
                LocalDateTime.of(2026, 1, 2, 10, 0)));
        entityManager.flush();
        entityManager.clear();

        List<Notification> notifications = notificationService.getNotifications();

        assertThat(notifications).extracting(Notification::getId)
                .containsExactly(newer.getId(), older.getId());
    }

    private Notification newNotification(LocalDateTime createdAt) {
        Notification notification = new Notification();
        notification.setEventId(1);
        notification.setUserId(2);
        notification.setType(NotificationType.EVENT_CANCELLED);
        notification.setTitle("Test");
        notification.setMessage("Test message");
        notification.setCreatedAt(createdAt);
        return notification;
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "pl.io.notifications.model")
    @ComponentScan(basePackages = "pl.io.notifications")
    static class TestApplication {
    }

}
