
package core.exceptions;

public class PostNotFoundException extends RuntimeException {
    public PostNotFoundException(String postId) {
        super("Post was not found: " + postId);
    }

    public PostNotFoundException(String postId, Throwable cause) {
        super("Post was not found: " + postId, cause);
    }
}
