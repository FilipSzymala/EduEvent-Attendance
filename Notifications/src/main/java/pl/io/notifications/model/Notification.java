package pl.io.notifications.model;

import java.time.LocalDateTime;

public class Notification {
    int id;
    int eventId;
    int userId;
    NotificationType type;
    String title;
    String message;
    boolean isRead=false;
    LocalDateTime createdAt;

    public void markAsRead() {
        isRead=true;
    }
}
