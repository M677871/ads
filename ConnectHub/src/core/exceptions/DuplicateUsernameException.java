
package core.exceptions;

/*
----------------
Class Description:
Represents an exception that signals an attempted reuse of an existing username.

Main Responsibility:
Its main responsibility is to report duplicate-username problems in a clear way.

Important Data Members:
It does not define additional data members beyond the message and optional cause stored by RuntimeException.

Project Role:
It fits into the overall project as a domain-specific error type for user management.
----------------
*/
public class DuplicateUsernameException extends RuntimeException {
    /*
    ----------------
    Description:
    Creates a new DuplicateUsernameException object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new DuplicateUsernameException instance is created with its internal fields initialized.
    ----------------
    */
    public DuplicateUsernameException(String username) {
        super("Username '" + username + "' already exists.");
    }

    /*
    ----------------
    Description:
    Creates a new DuplicateUsernameException object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new DuplicateUsernameException instance is created with its internal fields initialized.
    ----------------
    */
    public DuplicateUsernameException(String username, Throwable cause) {
        super("Username '" + username + "' already exists.", cause);
    }
}
