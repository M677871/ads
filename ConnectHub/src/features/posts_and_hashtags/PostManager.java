
package features.posts_and_hashtags;

import core.models.Comment;
import core.models.Post;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/*
----------------
Class Description:
Represents the business-logic layer for post operations.

Main Responsibility:
Its main responsibility is to create posts, delete posts, like posts, add comments, and search using hashtags.

Important Data Members:
Important data members include the PostStorage reference used to store and retrieve post data.

Project Role:
It fits into the overall project as the controller between the user interface and stored post data.
----------------
*/
public class PostManager {
    /*
    ----------------
    Class Description:
    Represents the possible status values returned by post-management operations.

    Main Responsibility:
    Its main responsibility is to label the outcome of creating, deleting, liking, and commenting on posts.

    Important Data Members:
    This enum does not store custom fields because each constant itself represents a result state.

    Project Role:
    It fits into the overall project by giving PostManager a consistent way to report operation outcomes.
    ----------------
    */
    public enum PostStatus {
        SUCCESS,
        INVALID_INPUT,
        POST_NOT_FOUND,
        ALREADY_LIKED
    }

    /*
    ----------------
    Class Description:
    Represents the result of a post-management operation.

    Main Responsibility:
    Its main responsibility is to bundle together the status, message, and optional post returned by PostManager.

    Important Data Members:
    Important data members include the status field, the message field, and the post field.

    Project Role:
    It fits into the overall project by providing structured responses from post-related business logic.
    ----------------
    */
    public static final class PostOperationResult {
        private final PostStatus status;
        private final String message;
        private final Post post;

        /*
        ----------------
        Description:
        Creates a new PostOperationResult object and initializes the data it needs to work.

        Pre-condition:
        None.

        Post-condition:
        A new PostOperationResult instance is created with its internal fields initialized.
        ----------------
        */
        private PostOperationResult(PostStatus status, String message, Post post) {
            this.status = status;
            this.message = message;
            this.post = post;
        }

        /*
        ----------------
        Description:
        Returns the status used by this post operation result.

        Pre-condition:
        None.

        Post-condition:
        The requested status is returned and the object state is not changed.
        ----------------
        */
        public PostStatus getStatus() {
            return status;
        }

        /*
        ----------------
        Description:
        Returns the message used by this post operation result.

        Pre-condition:
        None.

        Post-condition:
        The requested message is returned and the object state is not changed.
        ----------------
        */
        public String getMessage() {
            return message;
        }

        /*
        ----------------
        Description:
        Returns the post used by this post operation result.

        Pre-condition:
        None.

        Post-condition:
        The requested post is returned and the object state is not changed.
        ----------------
        */
        public Post getPost() {
            return post;
        }

        /*
        ----------------
        Description:
        Checks whether this operation satisfies the condition described by is success.

        Pre-condition:
        None.

        Post-condition:
        Returns true when the condition is satisfied; otherwise returns false.
        ----------------
        */
        public boolean isSuccess() {
            return status == PostStatus.SUCCESS;
        }
    }

    private final PostStorage storage;

    /*
    ----------------
    Description:
    Creates a new PostManager object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new PostManager instance is created with its internal fields initialized.
    ----------------
    */
    public PostManager(PostStorage storage) {
        this.storage = storage;
    }

    /*
    ----------------
    Description:
    Creates the requested post using the rules of this post manager.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new post is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
    public PostOperationResult createPost(String userId, String content) {
        String normalizedUserId = normalizeText(userId);
        String normalizedContent = normalizeText(content);
        if (normalizedUserId == null || normalizedContent == null) {
            return result(PostStatus.INVALID_INPUT, "User ID and post content cannot be empty.", null);
        }

        Post post = new Post(generateId("post"), normalizedUserId, normalizedContent, LocalDateTime.now(), null, null);
        storage.addPost(post);
        return result(PostStatus.SUCCESS, "Post created with ID " + post.getId() + ".", post);
    }

    /*
    ----------------
    Description:
    Deletes the requested post through this post manager.

    Pre-condition:
    The target item should exist if a successful delete is expected.

    Post-condition:
    The target post is removed when it is found, and the operation result is returned.
    ----------------
    */
    public PostOperationResult deletePost(String postId) {
        Post removedPost = storage.removePost(postId);
        if (removedPost == null) {
            return result(PostStatus.POST_NOT_FOUND, "Post was not found.", null);
        }
        return result(PostStatus.SUCCESS, "Post deleted.", removedPost);
    }

    /*
    ----------------
    Description:
    Performs the like post operation for this post manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public PostOperationResult likePost(String postId, String userId) {
        String normalizedUserId = normalizeText(userId);
        if (normalizedUserId == null) {
            return result(PostStatus.INVALID_INPUT, "User ID cannot be empty.", null);
        }

        Post post = storage.getPostById(postId);
        if (post == null) {
            return result(PostStatus.POST_NOT_FOUND, "Post was not found.", null);
        }
        if (!post.like(normalizedUserId)) {
            return result(PostStatus.ALREADY_LIKED, "User already liked this post.", post);
        }
        return result(PostStatus.SUCCESS, "Post liked.", post);
    }

    /*
    ----------------
    Description:
    Adds the requested comment to the data managed by this post manager.

    Pre-condition:
    Any required IDs or objects passed to the method should be valid.

    Post-condition:
    The requested comment is stored or linked when the operation succeeds, and the result of the operation is returned.
    ----------------
    */
    public PostOperationResult addComment(String postId, String userId, String content) {
        String normalizedUserId = normalizeText(userId);
        String normalizedContent = normalizeText(content);
        if (normalizedUserId == null || normalizedContent == null) {
            return result(PostStatus.INVALID_INPUT, "User ID and comment content cannot be empty.", null);
        }

        Post post = storage.getPostById(postId);
        if (post == null) {
            return result(PostStatus.POST_NOT_FOUND, "Post was not found.", null);
        }
        post.addComment(new Comment(generateId("comment"), post.getId(), normalizedUserId, normalizedContent));
        return result(PostStatus.SUCCESS, "Comment added.", post);
    }

    /*
    ----------------
    Description:
    Performs the search by hashtag operation for this post manager.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    public List<Post> searchByHashtag(String hashtag) {
        return storage.getPostsByIds(storage.getHashtagIndex().getPostIdsForHashtag(hashtag));
    }

    /*
    ----------------
    Description:
    Returns the most liked posts used by this post manager.

    Pre-condition:
    None.

    Post-condition:
    The requested most liked posts is returned and the object state is not changed.
    ----------------
    */
    public List<Post> getMostLikedPosts(int limit) {
        return new TrendingAnalyzer(storage).getMostLikedPosts(limit);
    }

    /*
    ----------------
    Description:
    Performs the result operation for this post manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static PostOperationResult result(PostStatus status, String message, Post post) {
        return new PostOperationResult(status, message, post);
    }

    /*
    ----------------
    Description:
    Performs the generate id operation for this post manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static String generateId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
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
