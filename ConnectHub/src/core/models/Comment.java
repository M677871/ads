package core.models;

import java.time.LocalDateTime;
import java.util.Objects;

public class Comment {
    private final String id;
    private final String postId;
    private final String userId;
    private final String content;
    private final LocalDateTime createdAt;

    public Comment(String id, String postId, String userId, String content) {
        this(id, postId, userId, content, LocalDateTime.now());
    }

    public Comment(String id, String postId, String userId, String content, LocalDateTime createdAt) {
        this.id = requireText(id, "id");
        this.postId = requireText(postId, "postId");
        this.userId = requireText(userId, "userId");
        this.content = requireText(content, "content");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt cannot be null");
    }

    public String getId() {
        return id;
    }

    public String getPostId() {
        return postId;
    }

    public String getUserId() {
        return userId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return value.trim();
    }
}
