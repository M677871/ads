
package features.posts_and_hashtags;

import core.models.Comment;
import core.models.Post;

import java.util.Collections;
import java.util.List;

public class CommentManager {
    private final PostManager postManager;
    private final PostStorage storage;

    public CommentManager(PostManager postManager, PostStorage storage) {
        this.postManager = postManager;
        this.storage = storage;
    }

    public PostManager.PostOperationResult addComment(String postId, String userId, String content) {
        return postManager.addComment(postId, userId, content);
    }

    public List<Comment> getCommentsForPost(String postId) {
        Post post = storage.getPostById(postId);
        if (post == null) {
            return Collections.emptyList();
        }
        return post.getComments();
    }
}
