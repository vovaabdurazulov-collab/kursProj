package model;

import java.sql.Timestamp;


public class PrivateMessage {

    private final int id;
    private final int conversationId;
    private final int senderId;
    private final int recipientId;
    private final String senderName;
    private final String message;
    private final Timestamp createdAt;
    private final boolean read;

    public PrivateMessage(
            int id,
            int conversationId,
            int senderId,
            int recipientId,
            String senderName,
            String message,
            Timestamp createdAt,
            boolean read
    ) {
        this.id = id;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.senderName = senderName;
        this.message = message;
        this.createdAt = createdAt;
        this.read = read;
    }

    public int getId() {
        return id;
    }

    public int getConversationId() {
        return conversationId;
    }

    public int getSenderId() {
        return senderId;
    }

    public int getRecipientId() {
        return recipientId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getMessage() {
        return message;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }
}