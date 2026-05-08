
package features.posts_and_hashtags;

import core.models.Comment;
import core.models.Post;

import java.util.Collections;
import java.util.List;

/*
----------------
Class Description:
Represents the helper that works with comments attached to posts.

Main Responsibility:
Its main responsibility is to forward comment creation requests and expose comments for a specific post.

Important Data Members:
Important data members include the PostManager and PostStorage references used to update and read post data.

Project Role:
It fits into the overall project as a thin service around comment-related post actions.
----------------
*/
public class CommentManager {
    private final PostManager postManager;
    private final PostStorage storage;

    /*
    ----------------
    Description:
    Creates a new CommentManager object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new CommentManager instance is created with its internal fields initialized.
    ----------------
    */
    public CommentManager(PostManager postManager, PostStorage storage) {
        this.postManager = postManager;
        this.storage = storage;
    }

    /*
    ----------------
    Description:
    Adds the requested comment to the data managed by this comment manager.

    Pre-condition:
    Any required IDs or objects passed to the method should be valid.

    Post-condition:
    The requested comment is stored or linked when the operation succeeds, and the result of the operation is returned.
    ----------------
    */
    public PostManager.PostOperationResult addComment(String postId, String userId, String content) {
        return postManager.addComment(postId, userId, content);
    }

    /*
    ----------------
    Description:
    Returns the comments for post used by this comment manager.

    Pre-condition:
    None.

    Post-condition:
    The requested comments for post is returned and the object state is not changed.
    ----------------
    */
    public List<Comment> getCommentsForPost(String postId) {
        Post post = storage.getPostById(postId);
        if (post == null) {
            return Collections.emptyList();
        }
        return post.getComments();
    }
}
