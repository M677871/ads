
package core.exceptions;

/*
----------------
Class Description:
Represents an exception that signals that a requested post could not be found.

Main Responsibility:
Its main responsibility is to report missing-post problems in a clear way.

Important Data Members:
It does not define additional data members beyond the message and optional cause stored by RuntimeException.

Project Role:
It fits into the overall project as a domain-specific error type for post operations.
----------------
*/
public class PostNotFoundException extends RuntimeException {
    /*
    ----------------
    Description:
    Creates a new PostNotFoundException object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new PostNotFoundException instance is created with its internal fields initialized.
    ----------------
    */
    public PostNotFoundException(String postId) {
        super("Post was not found: " + postId);
    }

    /*
    ----------------
    Description:
    Creates a new PostNotFoundException object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new PostNotFoundException instance is created with its internal fields initialized.
    ----------------
    */
    public PostNotFoundException(String postId, Throwable cause) {
        super("Post was not found: " + postId, cause);
    }
}
