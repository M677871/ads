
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

public class UserStorage {
    private final Map<String, User> usersById;
    private final Map<String, User> usersByUsername;
    private final List<User> users;
    private final UserFileHandler fileHandler;
    private Path usersFilePath;

    public UserStorage() {
        this(defaultUsersFilePath());
    }

    public UserStorage(Path usersFilePath) {
        this.usersById = new HashMap<>();
        this.usersByUsername = new HashMap<>();
        this.users = new ArrayList<>();
        this.fileHandler = new UserFileHandler();
        this.usersFilePath = usersFilePath;
    }

    public boolean addUser(User user) {
        if (user == null || containsId(user.getId()) || containsUsername(user.getUsername())) {
            return false;
        }

        usersById.put(user.getId(), user);
        usersByUsername.put(UserValidator.normalizeUsernameKey(user.getUsername()), user);
        users.add(user);
        return true;
    }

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

    public User getUserById(String userId) {
        return usersById.get(UserValidator.normalizeText(userId));
    }

    public User getUserByUsername(String username) {
        return usersByUsername.get(UserValidator.normalizeUsernameKey(username));
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    public Map<String, User> getUsersByIdSnapshot() {
        return new TreeMap<>(usersById);
    }

    public Map<String, User> getUsersByUsernameSnapshot() {
        return new TreeMap<>(usersByUsername);
    }

    public int size() {
        return users.size();
    }

    public void clear() {
        usersById.clear();
        usersByUsername.clear();
        users.clear();
    }

    public boolean containsId(String userId) {
        String normalizedId = UserValidator.normalizeText(userId);
        return normalizedId != null && usersById.containsKey(normalizedId);
    }

    public boolean containsUsername(String username) {
        String usernameKey = UserValidator.normalizeUsernameKey(username);
        return usernameKey != null && usersByUsername.containsKey(usernameKey);
    }

    public int load() throws IOException {
        clear();
        List<User> loadedUsers = fileHandler.loadFromFile(usersFilePath);
        for (User user : loadedUsers) {
            addUser(user);
        }
        return users.size();
    }

    public int save() throws IOException {
        return fileHandler.saveToFile(usersFilePath, Collections.unmodifiableList(users));
    }

    public Path getUsersFilePath() {
        return usersFilePath;
    }

    public void setUsersFilePath(Path usersFilePath) {
        this.usersFilePath = usersFilePath;
    }

    public static Path defaultUsersFilePath() {
        Path projectLocalPath = Paths.get("data", "users.txt");
        if (java.nio.file.Files.exists(projectLocalPath)) {
            return projectLocalPath;
        }
        return Paths.get("ConnectHub", "data", "users.txt");
    }
}
