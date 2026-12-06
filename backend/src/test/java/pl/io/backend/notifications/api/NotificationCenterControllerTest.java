package pl.io.backend.notifications.api;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import pl.io.backend.notifications.model.Notification;
import pl.io.backend.notifications.model.NotificationType;
import pl.io.backend.notifications.service.NotificationService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NotificationCenterControllerTest {
    private static final UUID NOTIFICATION_ID = UUID.fromString("00000000-0000-0000-0000-000000000007");
    private final NotificationService notificationService = mock(NotificationService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new NotificationCenterController(notificationService)).build();
    }

    @Test
    void listsAllNotificationsWithoutUserHeader() throws Exception {
        Notification notification = notification(NOTIFICATION_ID);
        when(notificationService.getNotifications()).thenReturn(List.of(notification));

        mvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(NOTIFICATION_ID.toString()))
                .andExpect(jsonPath("$[0].title").value("Tytuł"));

        verify(notificationService).getNotifications();
    }

    @Test
    void opensNotificationWithoutUserHeader() throws Exception {
        when(notificationService.getNotificationDetails(NOTIFICATION_ID)).thenReturn(notification(NOTIFICATION_ID));

        mvc.perform(get("/api/notifications/{notificationId}", NOTIFICATION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(NOTIFICATION_ID.toString()));

        verify(notificationService).getNotificationDetails(NOTIFICATION_ID);
    }

    @Test
    void marksNotificationAsReadWithoutUserHeader() throws Exception {
        mvc.perform(put("/api/notifications/{notificationId}/read", NOTIFICATION_ID))
                .andExpect(status().isNoContent());

        verify(notificationService).markAsRead(NOTIFICATION_ID);
    }

    @Test
    void mapsMissingNotificationToNotFound() throws Exception {
        UUID missingId = UUID.fromString("00000000-0000-0000-0000-000000000404");
        when(notificationService.getNotificationDetails(missingId))
                .thenThrow(new java.util.NoSuchElementException("Not found"));

        mvc.perform(get("/api/notifications/{notificationId}", missingId))
                .andExpect(status().isNotFound());
    }

    private static Notification notification(UUID id) {
        Notification notification = new Notification();
        notification.setId(id);
        notification.setEventId(UUID.fromString("00000000-0000-0000-0000-000000000007"));
        notification.setUserId(UUID.fromString("00000000-0000-0000-0000-000000000012"));
        notification.setType(NotificationType.EVENT_CANCELLED);
        notification.setTitle("Tytuł");
        notification.setMessage("Treść");
        notification.setCreatedAt(LocalDateTime.of(2026, 12, 5, 12, 0));
        return notification;
    }
}