
package app;

import core.models.User;

/*
----------------
Class Description:
Represents the current login session of the console application.

Main Responsibility:
Its main responsibility is to track which user is currently authenticated.

Important Data Members:
The important data member is currentUser, which stores the active user object or null when no one is logged in.

Project Role:
It fits into the overall project by supporting login-dependent actions in the main menu.
----------------
*/
public class SessionManager {
    private User currentUser;

    /*
    ----------------
    Description:
    Performs the login operation for this session manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public boolean login(User user) {
        if (user == null) {
            return false;
        }
        currentUser = user;
        return true;
    }

    /*
    ----------------
    Description:
    Performs the logout operation for this session manager.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    public void logout() {
        currentUser = null;
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by has current user.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public boolean hasCurrentUser() {
        return currentUser != null;
    }

    /*
    ----------------
    Description:
    Returns the current user used by this session manager.

    Pre-condition:
    None.

    Post-condition:
    The requested current user is returned and the object state is not changed.
    ----------------
    */
    public User getCurrentUser() {
        return currentUser;
    }

    /*
    ----------------
    Description:
    Returns the current user id used by this session manager.

    Pre-condition:
    None.

    Post-condition:
    The requested current user id is returned and the object state is not changed.
    ----------------
    */
    public String getCurrentUserId() {
        return currentUser == null ? null : currentUser.getId();
    }
}
