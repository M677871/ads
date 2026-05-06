
package features.posts_and_hashtags;

import core.models.Comment;
import core.models.Post;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class PostManager {
    public enum PostStatus {
        SUCCESS,
        INVALID_INPUT,
        POST_NOT_FOUND,
        ALREADY_LIKED
    }

    public static final class PostOperationResult {
        private final PostStatus status;
        private final String message;
        private final Post post;

        private PostOperationResult(PostStatus status, String message, Post post) {
            this.status = status;
            this.message = message;
            this.post = post;
        }

        public PostStatus getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public Post getPost() {
            return post;
        }

        public boolean isSuccess() {
            return status == PostStatus.SUCCESS;
        }
    }

    private final PostStorage storage;

    public PostManager(PostStorage storage) {
        this.storage = storage;
    }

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

    public PostOperationResult deletePost(String postId) {
        Post removedPost = storage.removePost(postId);
        if (removedPost == null) {
            return result(PostStatus.POST_NOT_FOUND, "Post was not found.", null);
        }
        return result(PostStatus.SUCCESS, "Post deleted.", removedPost);
    }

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

    public List<Post> searchByHashtag(String hashtag) {
        return storage.getPostsByIds(storage.getHashtagIndex().getPostIdsForHashtag(hashtag));
    }

    public List<Post> getMostLikedPosts(int limit) {
        return new TrendingAnalyzer(storage).getMostLikedPosts(limit);
    }

    private static PostOperationResult result(PostStatus status, String message, Post post) {
        return new PostOperationResult(status, message, post);
    }

    private static String generateId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private static String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
