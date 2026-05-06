package core.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Post {
    private final String id;
    private final String userId;
    private final String content;
    private final LocalDateTime createdAt;
    private final Set<String> likedByUserIds;
    private final List<Comment> comments;

    public Post(String id, String userId, String content) {
        this(id, userId, content, LocalDateTime.now(), new LinkedHashSet<>(), new ArrayList<>());
    }

    public Post(String id, String userId, String content, LocalDateTime createdAt,
                Set<String> likedByUserIds, List<Comment> comments) {
        this.id = requireText(id, "id");
        this.userId = requireText(userId, "userId");
        this.content = requireText(content, "content");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt cannot be null");
        this.likedByUserIds = new LinkedHashSet<>();
        if (likedByUserIds != null) {
            for (String likedByUserId : likedByUserIds) {
                String normalized = normalizeText(likedByUserId);
                if (normalized != null) {
                    this.likedByUserIds.add(normalized);
                }
            }
        }
        this.comments = new ArrayList<>();
        if (comments != null) {
            this.comments.addAll(comments);
        }
    }

    public String getId() {
        return id;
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

    public int getLikeCount() {
        return likedByUserIds.size();
    }

    public boolean like(String userId) {
        String normalizedUserId = normalizeText(userId);
        return normalizedUserId != null && likedByUserIds.add(normalizedUserId);
    }

    public boolean unlike(String userId) {
        String normalizedUserId = normalizeText(userId);
        return normalizedUserId != null && likedByUserIds.remove(normalizedUserId);
    }

    public boolean isLikedBy(String userId) {
        String normalizedUserId = normalizeText(userId);
        return normalizedUserId != null && likedByUserIds.contains(normalizedUserId);
    }

    public Set<String> getLikedByUserIds() {
        return Collections.unmodifiableSet(likedByUserIds);
    }

    public void addComment(Comment comment) {
        comments.add(Objects.requireNonNull(comment, "comment cannot be null"));
    }

    public List<Comment> getComments() {
        return Collections.unmodifiableList(comments);
    }

    private static String requireText(String value, String fieldName) {
        String normalized = normalizeText(value);
        if (normalized == null) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return normalized;
    }

    private static String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
