
package core.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String userIdOrUsername) {
        super("User was not found: " + userIdOrUsername);
    }

    public UserNotFoundException(String userIdOrUsername, Throwable cause) {
        super("User was not found: " + userIdOrUsername, cause);
    }
}
