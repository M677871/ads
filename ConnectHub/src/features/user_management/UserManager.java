
package features.user_management;

import core.models.User;
import core.utils.PasswordHasher;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/*
----------------
Class Description:
Represents the business-logic layer for user operations.

Main Responsibility:
Its main responsibility is to create, edit, search, delete, and authenticate users while enforcing validation rules.

Important Data Members:
Important data members include the UserStorage reference and the UserValidator used to check input.

Project Role:
It fits into the overall project as the controller between the user interface and stored user data.
----------------
*/
public class UserManager {
    /*
    ----------------
    Class Description:
    Represents the possible status values returned by user-management operations.

    Main Responsibility:
    Its main responsibility is to label the outcome of creating, editing, deleting, searching, and authenticating users.

    Important Data Members:
    This enum does not store custom fields because each constant itself represents a result state.

    Project Role:
    It fits into the overall project by giving UserManager a consistent way to report operation outcomes.
    ----------------
    */
    public enum UserStatus {
        SUCCESS,
        INVALID_INPUT,
        USER_NOT_FOUND,
        DUPLICATE_USERNAME,
        WEAK_PASSWORD,
        AUTHENTICATION_FAILED,
        PASSWORD_NOT_SET
    }

    /*
    ----------------
    Class Description:
    Represents the result of a user-management operation.

    Main Responsibility:
    Its main responsibility is to bundle together the status, message, and optional user returned by UserManager.

    Important Data Members:
    Important data members include the status field, the message field, and the user field.

    Project Role:
    It fits into the overall project by providing structured responses from user-related business logic.
    ----------------
    */
    public static final class UserOperationResult {
        private final UserStatus status;
        private final String message;
        private final User user;

        /*
        ----------------
        Description:
        Creates a new UserOperationResult object and initializes the data it needs to work.

        Pre-condition:
        None.

        Post-condition:
        A new UserOperationResult instance is created with its internal fields initialized.
        ----------------
        */
        private UserOperationResult(UserStatus status, String message, User user) {
            this.status = status;
            this.message = message;
            this.user = user;
        }

        /*
        ----------------
        Description:
        Returns the status used by this user operation result.

        Pre-condition:
        None.

        Post-condition:
        The requested status is returned and the object state is not changed.
        ----------------
        */
        public UserStatus getStatus() {
            return status;
        }

        /*
        ----------------
        Description:
        Returns the message used by this user operation result.

        Pre-condition:
        None.

        Post-condition:
        The requested message is returned and the object state is not changed.
        ----------------
        */
        public String getMessage() {
            return message;
        }

        /*
        ----------------
        Description:
        Returns the user used by this user operation result.

        Pre-condition:
        None.

        Post-condition:
        The requested user is returned and the object state is not changed.
        ----------------
        */
        public User getUser() {
            return user;
        }

        /*
        ----------------
        Description:
        Checks whether this operation satisfies the condition described by is success.

        Pre-condition:
        None.

        Post-condition:
        Returns true when the condition is satisfied; otherwise returns false.
        ----------------
        */
        public boolean isSuccess() {
            return status == UserStatus.SUCCESS;
        }
    }

    private final UserStorage storage;
    private final UserValidator validator;

    /*
    ----------------
    Description:
    Creates a new UserManager object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new UserManager instance is created with its internal fields initialized.
    ----------------
    */
    public UserManager(UserStorage storage) {
        this(storage, new UserValidator());
    }

    /*
    ----------------
    Description:
    Creates a new UserManager object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new UserManager instance is created with its internal fields initialized.
    ----------------
    */
    public UserManager(UserStorage storage, UserValidator validator) {
        this.storage = storage;
        this.validator = validator;
    }

    /*
    ----------------
    Description:
    Creates the requested user using the rules of this user manager.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new user is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
    public UserOperationResult createUser(String username, String name, String bio) {
        return result(UserStatus.INVALID_INPUT, "Password is required when creating a user.", null);
    }

    /*
    ----------------
    Description:
    Creates the requested user using the rules of this user manager.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new user is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Creates the requested user using the rules of this user manager.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new user is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Performs the authenticate operation for this user manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Deletes the requested user through this user manager.

    Pre-condition:
    The target item should exist if a successful delete is expected.

    Post-condition:
    The target user is removed when it is found, and the operation result is returned.
    ----------------
    */
    public UserOperationResult deleteUser(String userId) {
        User removedUser = storage.removeUser(userId);
        if (removedUser == null) {
            return result(UserStatus.USER_NOT_FOUND, "User was not found.", null);
        }
        return result(UserStatus.SUCCESS, "User deleted.", removedUser);
    }

    /*
    ----------------
    Description:
    Performs the edit user operation for this user manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Performs the search by id operation for this user manager.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    public UserOperationResult searchById(String userId) {
        User user = storage.getUserById(userId);
        if (user == null) {
            return result(UserStatus.USER_NOT_FOUND, "User was not found.", null);
        }
        return result(UserStatus.SUCCESS, "User found.", user);
    }

    /*
    ----------------
    Description:
    Performs the search by username operation for this user manager.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    public UserOperationResult searchByUsername(String username) {
        User user = storage.getUserByUsername(username);
        if (user == null) {
            return result(UserStatus.USER_NOT_FOUND, "User was not found.", null);
        }
        return result(UserStatus.SUCCESS, "User found.", user);
    }

    /*
    ----------------
    Description:
    Returns the all users used by this user manager.

    Pre-condition:
    None.

    Post-condition:
    The requested all users is returned and the object state is not changed.
    ----------------
    */
    public List<User> getAllUsers() {
        return storage.getAllUsers();
    }

    /*
    ----------------
    Description:
    Performs the result operation for this user manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static UserOperationResult result(UserStatus status, String message, User user) {
        return new UserOperationResult(status, message, user);
    }

    /*
    ----------------
    Description:
    Performs the generate id operation for this user manager.

    Pre-condition:
    None.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static String generateId() {
        return "user-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /*
    ----------------
    Description:
    Normalizes the provided optional text value into the format expected by the project.

    Pre-condition:
    None.

    Post-condition:
    Returns a cleaned version of the optional text value, or null/empty output when the input is not usable.
    ----------------
    */
    private static String normalizeOptionalText(String value) {
        String normalized = UserValidator.normalizeText(value);
        return normalized == null ? "" : normalized;
    }
}
