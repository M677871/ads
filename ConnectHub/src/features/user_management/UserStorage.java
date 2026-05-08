
package features.user_management;

import core.models.User;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/*
----------------
Class Description:
Represents the in-memory storage layer for user records.

Main Responsibility:
Its main responsibility is to keep users indexed for fast lookup and to coordinate loading and saving.

Important Data Members:
Important data members include the maps keyed by ID and username, the users list, the file handler, and the users file path.

Project Role:
It fits into the overall project as the persistence-aware repository behind user management.
----------------
*/
public class UserStorage {
    private final Map<String, User> usersById;
    private final Map<String, User> usersByUsername;
    private final List<User> users;
    private final UserFileHandler fileHandler;
    private Path usersFilePath;

    /*
    ----------------
    Description:
    Creates a new UserStorage object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new UserStorage instance is created with its internal fields initialized.
    ----------------
    */
    public UserStorage() {
        this(defaultUsersFilePath());
    }

    /*
    ----------------
    Description:
    Creates a new UserStorage object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new UserStorage instance is created with its internal fields initialized.
    ----------------
    */
    public UserStorage(Path usersFilePath) {
        this.usersById = new HashMap<>();
        this.usersByUsername = new HashMap<>();
        this.users = new ArrayList<>();
        this.fileHandler = new UserFileHandler();
        this.usersFilePath = usersFilePath;
    }

    /*
    ----------------
    Description:
    Adds the requested user to the data managed by this user storage.

    Pre-condition:
    Any required IDs or objects passed to the method should be valid.

    Post-condition:
    The requested user is stored or linked when the operation succeeds, and the result of the operation is returned.
    ----------------
    */
    public boolean addUser(User user) {
        if (user == null || containsId(user.getId()) || containsUsername(user.getUsername())) {
            return false;
        }

        usersById.put(user.getId(), user);
        usersByUsername.put(UserValidator.normalizeUsernameKey(user.getUsername()), user);
        users.add(user);
        return true;
    }

    /*
    ----------------
    Description:
    Removes the requested user from the data managed by this user storage.

    Pre-condition:
    The item to remove should already be present if a removal result is expected.

    Post-condition:
    The matching user is removed when found, and the removed value or operation result is returned.
    ----------------
    */
    public User removeUser(String userId) {
        String normalizedId = UserValidator.normalizeText(userId);
        User removedUser = usersById.remove(normalizedId);
        if (removedUser == null) {
            return null;
        }

        usersByUsername.remove(UserValidator.normalizeUsernameKey(removedUser.getUsername()));
        users.remove(removedUser);
        return removedUser;
    }

    /*
    ----------------
    Description:
    Performs the update user operation for this user storage.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public boolean updateUser(String userId, String username, String name, String bio) {
        User user = getUserById(userId);
        if (user == null) {
            return false;
        }

        String oldUsernameKey = UserValidator.normalizeUsernameKey(user.getUsername());
        String newUsernameKey = UserValidator.normalizeUsernameKey(username);
        User existingUsernameOwner = usersByUsername.get(newUsernameKey);
        if (existingUsernameOwner != null && !existingUsernameOwner.getId().equals(user.getId())) {
            return false;
        }

        user.setUsername(username);
        user.setName(name);
        user.setBio(bio);
        if (!oldUsernameKey.equals(newUsernameKey)) {
            usersByUsername.remove(oldUsernameKey);
            usersByUsername.put(newUsernameKey, user);
        }
        return true;
    }

    /*
    ----------------
    Description:
    Returns the user by id used by this user storage.

    Pre-condition:
    None.

    Post-condition:
    The requested user by id is returned and the object state is not changed.
    ----------------
    */
    public User getUserById(String userId) {
        return usersById.get(UserValidator.normalizeText(userId));
    }

    /*
    ----------------
    Description:
    Returns the user by username used by this user storage.

    Pre-condition:
    None.

    Post-condition:
    The requested user by username is returned and the object state is not changed.
    ----------------
    */
    public User getUserByUsername(String username) {
        return usersByUsername.get(UserValidator.normalizeUsernameKey(username));
    }

    /*
    ----------------
    Description:
    Returns the all users used by this user storage.

    Pre-condition:
    None.

    Post-condition:
    The requested all users is returned and the object state is not changed.
    ----------------
    */
    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    /*
    ----------------
    Description:
    Returns the users by id snapshot used by this user storage.

    Pre-condition:
    None.

    Post-condition:
    The requested users by id snapshot is returned and the object state is not changed.
    ----------------
    */
    public Map<String, User> getUsersByIdSnapshot() {
        return new TreeMap<>(usersById);
    }

    /*
    ----------------
    Description:
    Returns the users by username snapshot used by this user storage.

    Pre-condition:
    None.

    Post-condition:
    The requested users by username snapshot is returned and the object state is not changed.
    ----------------
    */
    public Map<String, User> getUsersByUsernameSnapshot() {
        return new TreeMap<>(usersByUsername);
    }

    /*
    ----------------
    Description:
    Performs the size operation for this user storage.

    Pre-condition:
    None.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public int size() {
        return users.size();
    }

    /*
    ----------------
    Description:
    Clears the data currently stored in this user storage.

    Pre-condition:
    None.

    Post-condition:
    The relevant in-memory collections are emptied.
    ----------------
    */
    public void clear() {
        usersById.clear();
        usersByUsername.clear();
        users.clear();
    }

    /*
    ----------------
    Description:
    Performs the contains id operation for this user storage.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public boolean containsId(String userId) {
        String normalizedId = UserValidator.normalizeText(userId);
        return normalizedId != null && usersById.containsKey(normalizedId);
    }

    /*
    ----------------
    Description:
    Performs the contains username operation for this user storage.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public boolean containsUsername(String username) {
        String usernameKey = UserValidator.normalizeUsernameKey(username);
        return usernameKey != null && usersByUsername.containsKey(usernameKey);
    }

    /*
    ----------------
    Description:
    Loads data needed by this user storage from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
    public int load() throws IOException {
        clear();
        List<User> loadedUsers = fileHandler.loadFromFile(usersFilePath);
        for (User user : loadedUsers) {
            addUser(user);
        }
        return users.size();
    }

    /*
    ----------------
    Description:
    Saves the current data managed by this user storage to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
    public int save() throws IOException {
        return fileHandler.saveToFile(usersFilePath, Collections.unmodifiableList(users));
    }

    /*
    ----------------
    Description:
    Returns the users file path used by this user storage.

    Pre-condition:
    None.

    Post-condition:
    The requested users file path is returned and the object state is not changed.
    ----------------
    */
    public Path getUsersFilePath() {
        return usersFilePath;
    }

    /*
    ----------------
    Description:
    Updates the users file path stored in this user storage.

    Pre-condition:
    The provided value should be valid for the field being updated.

    Post-condition:
    The stored users file path is updated to match the provided value.
    ----------------
    */
    public void setUsersFilePath(Path usersFilePath) {
        this.usersFilePath = usersFilePath;
    }

    /*
    ----------------
    Description:
    Performs the default users file path operation for this user storage.

    Pre-condition:
    None.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public static Path defaultUsersFilePath() {
        Path projectLocalPath = Paths.get("data", "users.txt");
        if (java.nio.file.Files.exists(projectLocalPath)) {
            return projectLocalPath;
        }
        return Paths.get("ConnectHub", "data", "users.txt");
    }
}
