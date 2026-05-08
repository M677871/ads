package core.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/*
----------------
Class Description:
Represents a social media post created by a user.

Main Responsibility:
Its main responsibility is to store post text together with likes, comments, and creation time.

Important Data Members:
Important data members include the post ID, author user ID, content, createdAt value, likedByUserIds set, and comments list.

Project Role:
It fits into the overall project as the core content model used by feeds, hashtags, likes, and comments.
----------------
*/
public class Post {
    private final String id;
    private final String userId;
    private final String content;
    private final LocalDateTime createdAt;
    private final Set<String> likedByUserIds;
    private final List<Comment> comments;

    /*
    ----------------
    Description:
    Creates a new Post object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new Post instance is created with its internal fields initialized.
    ----------------
    */
    public Post(String id, String userId, String content) {
        this(id, userId, content, LocalDateTime.now(), new LinkedHashSet<>(), new ArrayList<>());
    }

    /*
    ----------------
    Description:
    Creates a new Post object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new Post instance is created with its internal fields initialized.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Returns the id used by this post.

    Pre-condition:
    None.

    Post-condition:
    The requested id is returned and the object state is not changed.
    ----------------
    */
    public String getId() {
        return id;
    }

    /*
    ----------------
    Description:
    Returns the user id used by this post.

    Pre-condition:
    None.

    Post-condition:
    The requested user id is returned and the object state is not changed.
    ----------------
    */
    public String getUserId() {
        return userId;
    }

    /*
    ----------------
    Description:
    Returns the content used by this post.

    Pre-condition:
    None.

    Post-condition:
    The requested content is returned and the object state is not changed.
    ----------------
    */
    public String getContent() {
        return content;
    }

    /*
    ----------------
    Description:
    Returns the created at used by this post.

    Pre-condition:
    None.

    Post-condition:
    The requested created at is returned and the object state is not changed.
    ----------------
    */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /*
    ----------------
    Description:
    Returns the like count used by this post.

    Pre-condition:
    None.

    Post-condition:
    The requested like count is returned and the object state is not changed.
    ----------------
    */
    public int getLikeCount() {
        return likedByUserIds.size();
    }

    /*
    ----------------
    Description:
    Performs the like operation for this post.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public boolean like(String userId) {
        String normalizedUserId = normalizeText(userId);
        return normalizedUserId != null && likedByUserIds.add(normalizedUserId);
    }

    /*
    ----------------
    Description:
    Performs the unlike operation for this post.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public boolean unlike(String userId) {
        String normalizedUserId = normalizeText(userId);
        return normalizedUserId != null && likedByUserIds.remove(normalizedUserId);
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is liked by.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public boolean isLikedBy(String userId) {
        String normalizedUserId = normalizeText(userId);
        return normalizedUserId != null && likedByUserIds.contains(normalizedUserId);
    }

    /*
    ----------------
    Description:
    Returns the liked by user ids used by this post.

    Pre-condition:
    None.

    Post-condition:
    The requested liked by user ids is returned and the object state is not changed.
    ----------------
    */
    public Set<String> getLikedByUserIds() {
        return Collections.unmodifiableSet(likedByUserIds);
    }

    /*
    ----------------
    Description:
    Adds the requested comment to the data managed by this post.

    Pre-condition:
    Any required IDs or objects passed to the method should be valid.

    Post-condition:
    The requested comment is stored or linked when the operation succeeds, and the result of the operation is returned.
    ----------------
    */
    public void addComment(Comment comment) {
        comments.add(Objects.requireNonNull(comment, "comment cannot be null"));
    }

    /*
    ----------------
    Description:
    Returns the comments used by this post.

    Pre-condition:
    None.

    Post-condition:
    The requested comments is returned and the object state is not changed.
    ----------------
    */
    public List<Comment> getComments() {
        return Collections.unmodifiableList(comments);
    }

    /*
    ----------------
    Description:
    Validates that the required value or condition is present before continuing.

    Pre-condition:
    The required input should be supplied for validation.

    Post-condition:
    Returns the validated value or throws an exception when the requirement is not met.
    ----------------
    */
    private static String requireText(String value, String fieldName) {
        String normalized = normalizeText(value);
        if (normalized == null) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return normalized;
    }

    /*
    ----------------
    Description:
    Normalizes the provided text value into the format expected by the project.

    Pre-condition:
    None.

    Post-condition:
    Returns a cleaned version of the text value, or null/empty output when the input is not usable.
    ----------------
    */
    private static String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
