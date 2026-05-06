
package features.user_management;

import core.models.User;

import java.util.List;
import java.util.UUID;

public class UserManager {
    public enum UserStatus {
        SUCCESS,
        INVALID_INPUT,
        USER_NOT_FOUND,
        DUPLICATE_USERNAME
    }

    public static final class UserOperationResult {
        private final UserStatus status;
        private final String message;
        private final User user;

        private UserOperationResult(UserStatus status, String message, User user) {
            this.status = status;
            this.message = message;
            this.user = user;
        }

        public UserStatus getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public User getUser() {
            return user;
        }

        public boolean isSuccess() {
            return status == UserStatus.SUCCESS;
        }
    }

    private final UserStorage storage;
    private final UserValidator validator;

    public UserManager(UserStorage storage) {
        this(storage, new UserValidator());
    }

    public UserManager(UserStorage storage, UserValidator validator) {
        this.storage = storage;
        this.validator = validator;
    }

    public UserOperationResult createUser(String username, String name, String bio) {
        String normalizedUsername = UserValidator.normalizeText(username);
        String normalizedName = UserValidator.normalizeText(name);
        String normalizedBio = normalizeOptionalText(bio);

        if (!validator.isValidUsername(normalizedUsername) || !validator.isValidName(normalizedName)
                || !validator.isValidBio(normalizedBio)) {
            return result(UserStatus.INVALID_INPUT,
                    "Username must be 3-20 letters, numbers, underscores, or dots; name cannot be empty.",
                    null);
        }
        if (storage.containsUsername(normalizedUsername)) {
            return result(UserStatus.DUPLICATE_USERNAME, "Username already exists.", null);
        }

        User user = new User(generateId(), normalizedUsername, normalizedName, normalizedBio);
        storage.addUser(user);
        return result(UserStatus.SUCCESS, "User created with ID " + user.getId() + ".", user);
    }

    public UserOperationResult deleteUser(String userId) {
        User removedUser = storage.removeUser(userId);
        if (removedUser == null) {
            return result(UserStatus.USER_NOT_FOUND, "User was not found.", null);
        }
        return result(UserStatus.SUCCESS, "User deleted.", removedUser);
    }

    public UserOperationResult editUser(String userId, String username, String name, String bio) {
        String normalizedId = UserValidator.normalizeText(userId);
        String normalizedUsername = UserValidator.normalizeText(username);
        String normalizedName = UserValidator.normalizeText(name);
        String normalizedBio = normalizeOptionalText(bio);

        if (!validator.isValidId(normalizedId) || !validator.isValidUsername(normalizedUsername)
                || !validator.isValidName(normalizedName) || !validator.isValidBio(normalizedBio)) {
            return result(UserStatus.INVALID_INPUT, "Invalid user profile information.", null);
        }

        User user = storage.getUserById(normalizedId);
        if (user == null) {
            return result(UserStatus.USER_NOT_FOUND, "User was not found.", null);
        }

        User usernameOwner = storage.getUserByUsername(normalizedUsername);
        if (usernameOwner != null && !usernameOwner.getId().equals(user.getId())) {
            return result(UserStatus.DUPLICATE_USERNAME, "Username already exists.", user);
        }

        storage.updateUser(normalizedId, normalizedUsername, normalizedName, normalizedBio);
        return result(UserStatus.SUCCESS, "User profile updated.", user);
    }

    public UserOperationResult searchById(String userId) {
        User user = storage.getUserById(userId);
        if (user == null) {
            return result(UserStatus.USER_NOT_FOUND, "User was not found.", null);
        }
        return result(UserStatus.SUCCESS, "User found.", user);
    }

    public UserOperationResult searchByUsername(String username) {
        User user = storage.getUserByUsername(username);
        if (user == null) {
            return result(UserStatus.USER_NOT_FOUND, "User was not found.", null);
        }
        return result(UserStatus.SUCCESS, "User found.", user);
    }

    public List<User> getAllUsers() {
        return storage.getAllUsers();
    }

    private static UserOperationResult result(UserStatus status, String message, User user) {
        return new UserOperationResult(status, message, user);
    }

    private static String generateId() {
        return "user-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private static String normalizeOptionalText(String value) {
        String normalized = UserValidator.normalizeText(value);
        return normalized == null ? "" : normalized;
    }
}
