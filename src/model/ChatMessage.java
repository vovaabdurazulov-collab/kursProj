
package model;

import java.sql.Timestamp;

public class ChatMessage {

    private final int id;
    private final int userId;
    private final String username;
    private final String message;
    private final Timestamp createdAt;
    private final boolean online;

    public ChatMessage(
            int id,
            String username,
            String message,
            Timestamp createdAt,
            boolean online,
            int userId
    ) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.message = message;
        this.createdAt = createdAt;
        this.online = online;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getMessage() {
        return message;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public boolean isOnline() {
        return online;
    }
}
