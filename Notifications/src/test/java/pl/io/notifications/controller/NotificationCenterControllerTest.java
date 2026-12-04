package pl.io.notifications.controller;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import pl.io.notifications.model.Notification;
import pl.io.notifications.service.NotificationService;

class NotificationCenterControllerTest {
    @Test
    void delegatesNotificationCenterOperationsToService() {
        NotificationService notificationService = mock(NotificationService.class);
        Notification notification = mock(Notification.class);
        List<Notification> notifications = List.of(notification);
        when(notificationService.getNotifications()).thenReturn(notifications);
        when(notificationService.getNotificationDetails(7)).thenReturn(notification);
        NotificationCenterController controller = new NotificationCenterController(notificationService);

        assertSame(notifications, controller.getNotifications());
        assertSame(notification, controller.openNotification(7));
        controller.markAsRead(7);

        verify(notificationService).getNotifications();
        verify(notificationService).getNotificationDetails(7);
        verify(notificationService).markAsRead(7);
    }
}