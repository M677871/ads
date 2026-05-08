
package core.exceptions;

/*
----------------
Class Description:
Represents an exception that signals that a requested user could not be found.

Main Responsibility:
Its main responsibility is to report missing-user problems in a clear way.

Important Data Members:
It does not define additional data members beyond the message and optional cause stored by RuntimeException.

Project Role:
It fits into the overall project as a domain-specific error type for user-related operations.
----------------
*/
public class UserNotFoundException extends RuntimeException {
    /*
    ----------------
    Description:
    Creates a new UserNotFoundException object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new UserNotFoundException instance is created with its internal fields initialized.
    ----------------
    */
    public UserNotFoundException(String userIdOrUsername) {
        super("User was not found: " + userIdOrUsername);
    }

    /*
    ----------------
    Description:
    Creates a new UserNotFoundException object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new UserNotFoundException instance is created with its internal fields initialized.
    ----------------
    */
    public UserNotFoundException(String userIdOrUsername, Throwable cause) {
        super("User was not found: " + userIdOrUsername, cause);
    }
}
