package com.vaadinfreecomponentskit.kit.notification;

import java.time.LocalDateTime;

public class NotificationItem {
    private String id;
    private String text;
    private LocalDateTime timestamp;
    private boolean isRead;

    public NotificationItem(String id, String text, LocalDateTime timestamp, boolean isRead) {
        this.id = id;
        this.text = text;
        this.timestamp = timestamp;
        this.isRead = isRead;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
