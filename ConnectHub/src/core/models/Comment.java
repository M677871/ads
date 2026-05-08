package core.models;

import java.time.LocalDateTime;
import java.util.Objects;

/*
----------------
Class Description:
Represents a comment written on a specific post by a specific user.

Main Responsibility:
Its main responsibility is to store the identity, author, content, and timestamp of one comment.

Important Data Members:
Important data members include the comment ID, post ID, user ID, content, and creation time.

Project Role:
It fits into the overall project as the discussion unit attached to posts.
----------------
*/
public class Comment {
    private final String id;
    private final String postId;
    private final String userId;
    private final String content;
    private final LocalDateTime createdAt;

    /*
    ----------------
    Description:
    Creates a new Comment object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new Comment instance is created with its internal fields initialized.
    ----------------
    */
    public Comment(String id, String postId, String userId, String content) {
        this(id, postId, userId, content, LocalDateTime.now());
    }

    /*
    ----------------
    Description:
    Creates a new Comment object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new Comment instance is created with its internal fields initialized.
    ----------------
    */
    public Comment(String id, String postId, String userId, String content, LocalDateTime createdAt) {
        this.id = requireText(id, "id");
        this.postId = requireText(postId, "postId");
        this.userId = requireText(userId, "userId");
        this.content = requireText(content, "content");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt cannot be null");
    }

    /*
    ----------------
    Description:
    Returns the id used by this comment.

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
    Returns the post id used by this comment.

    Pre-condition:
    None.

    Post-condition:
    The requested post id is returned and the object state is not changed.
    ----------------
    */
    public String getPostId() {
        return postId;
    }

    /*
    ----------------
    Description:
    Returns the user id used by this comment.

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
    Returns the content used by this comment.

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
    Returns the created at used by this comment.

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
    Validates that the required value or condition is present before continuing.

    Pre-condition:
    The required input should be supplied for validation.

    Post-condition:
    Returns the validated value or throws an exception when the requirement is not met.
    ----------------
    */
    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return value.trim();
    }
}
