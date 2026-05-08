
package core.exceptions;

public class DuplicateUsernameException extends RuntimeException {
    public DuplicateUsernameException(String username) {
        super("Username '" + username + "' already exists.");
    }

    public DuplicateUsernameException(String username, Throwable cause) {
        super("Username '" + username + "' already exists.", cause);
    }
}
