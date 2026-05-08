
package features.user_management;

import core.models.User;
import core.utils.PasswordHasher;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class UserManager {
    public enum UserStatus {
        SUCCESS,
        INVALID_INPUT,
        USER_NOT_FOUND,
        DUPLICATE_USERNAME,
        WEAK_PASSWORD,
        AUTHENTICATION_FAILED,
        PASSWORD_NOT_SET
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
        return result(UserStatus.INVALID_INPUT, "Password is required when creating a user.", null);
    }

    public UserOperationResult createUser(String username, String name, String bio, String password) {
        char[] passwordChars = password == null ? null : password.toCharArray();
        try {
            return createUser(username, name, bio, passwordChars);
        } finally {
            if (passwordChars != null) {
                Arrays.fill(passwordChars, '\0');
            }
        }
    }

    public UserOperationResult createUser(String username, String name, String bio, char[] password) {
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
            return result(UserStatus.DUPLICATE_USERNAME,
                    "Username '" + normalizedUsername + "' is already registered. Choose another username.",
                    null);
        }
        if (password == null || !validator.isStrongPassword(new String(password), normalizedUsername)) {
            return result(UserStatus.WEAK_PASSWORD, validator.getPasswordRules(), null);
        }

        User user = new User(generateId(), normalizedUsername, normalizedName, normalizedBio,
                PasswordHasher.hashPassword(password));
        storage.addUser(user);
        return result(UserStatus.SUCCESS, "User created with ID " + user.getId() + ".", user);
    }

    public UserOperationResult authenticate(String usernameOrId, String password) {
        String normalizedQuery = UserValidator.normalizeText(usernameOrId);
        if (normalizedQuery == null || password == null || password.isEmpty()) {
            return result(UserStatus.AUTHENTICATION_FAILED, "Invalid username/user ID or password.", null);
        }

        User user = storage.getUserByUsername(normalizedQuery);
        if (user == null) {
            user = storage.getUserById(normalizedQuery);
        }
        if (user == null) {
            return result(UserStatus.AUTHENTICATION_FAILED, "Invalid username/user ID or password.", null);
        }
        if (!user.hasPasswordHash()) {
            return result(UserStatus.PASSWORD_NOT_SET,
                    "This account was loaded from an older users.txt format and has no password. "
                            + "Register a new account or reset this record.",
                    null);
        }
        if (!PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
            return result(UserStatus.AUTHENTICATION_FAILED, "Invalid username/user ID or password.", null);
        }

        return result(UserStatus.SUCCESS, "Login successful.", user);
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
            return result(UserStatus.DUPLICATE_USERNAME,
                    "Username '" + normalizedUsername + "' is already registered. Choose another username.",
                    user);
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
