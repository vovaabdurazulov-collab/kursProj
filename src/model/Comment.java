package model;

import java.sql.Timestamp;

public class Comment {

    private int id;
    private int newsId;
    private int userId;
    private String username;
    private String content;
    private Timestamp createdAt;

    public Comment(int newsId, int userId, String content) {
        this.newsId = newsId;
        this.userId = userId;
        this.content = content;
    }

    public Comment(int id, int newsId, int userId,
                   String username, String content,
                   Timestamp createdAt) {

        this.id = id;
        this.newsId = newsId;
        this.userId = userId;
        this.username = username;
        this.content = content;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getNewsId() {
        return newsId;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getContent() {
        return content;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }
}