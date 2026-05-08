
package features.user_management;

import core.models.User;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/*
----------------
Class Description:
Represents the standalone console menu for testing the user-management feature.

Main Responsibility:
Its main responsibility is to read commands from the user and call the user manager and storage classes.

Important Data Members:
Important data members include the storage object, the manager object, and the scanner used for input.

Project Role:
It fits into the overall project as a focused interface and self-test entry point for user operations.
----------------
*/
public class UserMenu {
    private final UserStorage storage;
    private final UserManager userManager;
    private final Scanner scanner;

    /*
    ----------------
    Description:
    Creates a new UserMenu object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new UserMenu instance is created with its internal fields initialized.
    ----------------
    */
    public UserMenu() {
        this(new UserStorage(), new Scanner(System.in));
    }

    /*
    ----------------
    Description:
    Creates a new UserMenu object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new UserMenu instance is created with its internal fields initialized.
    ----------------
    */
    public UserMenu(UserStorage storage, Scanner scanner) {
        this.storage = storage;
        this.userManager = new UserManager(storage);
        this.scanner = scanner;
    }

    /*
    ----------------
    Description:
    Starts the standalone user-management menu or runs its self-test mode.

    Pre-condition:
    None.

    Post-condition:
    The selected menu flow or self-test flow is executed.
    ----------------
    */
    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTest();
            return;
        }

        UserMenu userMenu = new UserMenu();
        userMenu.autoLoad();
        userMenu.start();
    }

    /*
    ----------------
    Description:
    Runs the interactive user-management menu until the user exits.

    Pre-condition:
    The menu object should be fully constructed and the scanner should be available.

    Post-condition:
    User-management commands are processed until the loop ends.
    ----------------
    */
    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose option: ");

            switch (choice) {
                case "1":
                    loadUsers();
                    break;
                case "2":
                    saveUsers();
                    break;
                case "3":
                    createUser();
                    break;
                case "4":
                    deleteUser();
                    break;
                case "5":
                    searchById();
                    break;
                case "6":
                    searchByUsername();
                    break;
                case "7":
                    editUser();
                    break;
                case "8":
                    showAllUsers();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    /*
    ----------------
    Description:
    Automatically performs the startup step named auto load.

    Pre-condition:
    Any required files or helpers should be available if data is expected to load.

    Post-condition:
    Startup work is attempted and the object state is updated to reflect the result.
    ----------------
    */
    private void autoLoad() {
        try {
            int userCount = storage.load();
            if (userCount > 0) {
                System.out.println("Loaded " + userCount + " users from " + storage.getUsersFilePath() + ".");
            }
        } catch (IOException ex) {
            System.out.println("Could not load users file: " + ex.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Displays information needed for the print menu step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void printMenu() {
        System.out.println();
        System.out.println("=== ConnectHub User Management ===");
        System.out.println("1. Load users");
        System.out.println("2. Save users");
        System.out.println("3. Create user");
        System.out.println("4. Delete user");
        System.out.println("5. Search user by ID");
        System.out.println("6. Search user by username");
        System.out.println("7. Edit user profile");
        System.out.println("8. Show all users");
        System.out.println("0. Exit");
    }

    /*
    ----------------
    Description:
    Loads data needed by this user menu from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
    private void loadUsers() {
        try {
            int userCount = storage.load();
            System.out.println("Loaded " + userCount + " users.");
        } catch (IOException ex) {
            System.out.println("Load failed: " + ex.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Saves the current data managed by this user menu to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
    private void saveUsers() {
        try {
            int userCount = storage.save();
            System.out.println("Saved " + userCount + " users.");
        } catch (IOException ex) {
            System.out.println("Save failed: " + ex.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Creates the requested user using the rules of this user menu.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new user is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
    private void createUser() {
        String username = readLine("Username: ");
        if (storage.containsUsername(username)) {
            System.out.println("Username '" + username.trim()
                    + "' is already registered. Choose another username.");
            return;
        }
        String name = readLine("Name: ");
        String bio = readLine("Bio: ");
        String password = readLine("Password: ");
        String confirmPassword = readLine("Confirm password: ");
        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match.");
            return;
        }
        System.out.println(userManager.createUser(username, name, bio, password).getMessage());
    }

    /*
    ----------------
    Description:
    Deletes the requested user through this user menu.

    Pre-condition:
    The target item should exist if a successful delete is expected.

    Post-condition:
    The target user is removed when it is found, and the operation result is returned.
    ----------------
    */
    private void deleteUser() {
        String userId = readLine("User ID: ");
        System.out.println(userManager.deleteUser(userId).getMessage());
    }

    /*
    ----------------
    Description:
    Performs the search by id operation for this user menu.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    private void searchById() {
        String userId = readLine("User ID: ");
        printUserResult(userManager.searchById(userId));
    }

    /*
    ----------------
    Description:
    Performs the search by username operation for this user menu.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    private void searchByUsername() {
        String username = readLine("Username: ");
        printUserResult(userManager.searchByUsername(username));
    }

    /*
    ----------------
    Description:
    Performs the edit user operation for this user menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void editUser() {
        String userId = readLine("User ID: ");
        String username = readLine("New username: ");
        String name = readLine("New name: ");
        String bio = readLine("New bio: ");
        System.out.println(userManager.editUser(userId, username, name, bio).getMessage());
    }

    /*
    ----------------
    Description:
    Displays information needed for the show all users step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void showAllUsers() {
        printUsers("All users", userManager.getAllUsers());
    }

    /*
    ----------------
    Description:
    Displays information needed for the print user result step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void printUserResult(UserManager.UserOperationResult result) {
        System.out.println(result.getMessage());
        if (result.getUser() != null) {
            System.out.println(result.getUser());
        }
    }

    /*
    ----------------
    Description:
    Displays information needed for the print users step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void printUsers(String title, List<User> users) {
        if (users.isEmpty()) {
            System.out.println(title + ": none");
            return;
        }

        System.out.println(title + ":");
        for (User user : users) {
            System.out.println(user);
        }
    }

    /*
    ----------------
    Description:
    Reads input needed for the read line step.

    Pre-condition:
    The scanner or console input source should be available.

    Post-condition:
    A value is read, normalized if needed, and returned to the caller.
    ----------------
    */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /*
    ----------------
    Description:
    Runs the self test process defined by this class.

    Pre-condition:
    Any required setup for the process should already be complete.

    Post-condition:
    The requested process is executed and its effects are applied.
    ----------------
    */
    private static void runSelfTest() {
        Path tempFile = null;
        try {
            tempFile = Files.createTempFile("connecthub-users-", ".txt");
            UserStorage storage = new UserStorage(tempFile);
            UserManager manager = new UserManager(storage);

            User first = requireUser(manager.createUser("alice", "Alice Ahmed", "Graph explorer", "Strong!2026A"),
                    "create first user");
            User second = requireUser(manager.createUser("bob_2", "Bob Nassar", "Posts about Java", "Strong!2026B"),
                    "create second user");

            require(manager.createUser("ALICE", "Other Alice", "", "Other!2026").getStatus()
                    == UserManager.UserStatus.DUPLICATE_USERNAME, "reject duplicate username case-insensitively");
            require(manager.createUser("weakuser", "Weak User", "", "123").getStatus()
                    == UserManager.UserStatus.WEAK_PASSWORD, "reject weak password");
            require(manager.authenticate("alice", "wrong").getStatus()
                    == UserManager.UserStatus.AUTHENTICATION_FAILED, "reject wrong password");
            require(manager.authenticate("alice", "Strong!2026A").isSuccess(), "accept correct password");
            require(manager.searchById(first.getId()).getUser().equals(first), "search user by ID");
            require(manager.searchByUsername("BOB_2").getUser().equals(second), "search username case-insensitively");

            require(manager.editUser(second.getId(), "bobby", "Bob Nassar", "Updated bio").isSuccess(),
                    "edit profile");
            require(storage.getUserByUsername("bob_2") == null, "old username index removed");
            require(storage.getUserByUsername("bobby").getBio().equals("Updated bio"), "new username index added");
            require(manager.editUser(first.getId(), "bobby", "Alice Ahmed", "").getStatus()
                    == UserManager.UserStatus.DUPLICATE_USERNAME, "reject duplicate username on edit");

            require(manager.deleteUser(first.getId()).isSuccess(), "delete user");
            require(manager.searchById(first.getId()).getStatus() == UserManager.UserStatus.USER_NOT_FOUND,
                    "deleted user not searchable");

            int saved = storage.save();
            UserStorage loadedStorage = new UserStorage(tempFile);
            int loaded = loadedStorage.load();
            require(saved == 1 && loaded == 1, "persistence counts");
            require(loadedStorage.getUserByUsername("bobby") != null, "persist username index");
            require(loadedStorage.getUserByUsername("bobby").hasPasswordHash(), "persist password hash");
            require(!loadedStorage.getUserByUsername("bobby").getPasswordHash().contains("Strong!2026B"),
                    "do not persist plaintext password");

            System.out.println("User management self-test passed.");
        } catch (IOException ex) {
            throw new IllegalStateException("Self-test failed: " + ex.getMessage(), ex);
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                    // Temp cleanup failure does not change user feature correctness.
                }
            }
        }
    }

    /*
    ----------------
    Description:
    Validates that the required value or condition is present before continuing.

    Pre-condition:
    The required input should be supplied for validation.

    Post-condition:
    Returns the validated value or throws an exception when the requirement is not met.
    ----------------
    */
    private static User requireUser(UserManager.UserOperationResult result, String testName) {
        require(result.isSuccess() && result.getUser() != null, testName);
        return result.getUser();
    }

    /*
    ----------------
    Description:
    Checks a test condition and stops the self-test if the condition is false.

    Pre-condition:
    The condition value and test name should be provided.

    Post-condition:
    No action is taken when the condition is true; otherwise an exception is thrown.
    ----------------
    */
    private static void require(boolean condition, String testName) {
        if (!condition) {
            throw new IllegalStateException("Self-test failed: " + testName);
        }
    }
}
