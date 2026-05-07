
package app;

import core.models.User;

public class SessionManager {
    private User currentUser;

    public boolean login(User user) {
        if (user == null) {
            return false;
        }
        currentUser = user;
        return true;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean hasCurrentUser() {
        return currentUser != null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String getCurrentUserId() {
        return currentUser == null ? null : currentUser.getId();
    }
}
