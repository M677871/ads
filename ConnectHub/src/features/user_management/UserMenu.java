
package features.user_management;

import core.models.User;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class UserMenu {
    private final UserStorage storage;
    private final UserManager userManager;
    private final Scanner scanner;

    public UserMenu() {
        this(new UserStorage(), new Scanner(System.in));
    }

    public UserMenu(UserStorage storage, Scanner scanner) {
        this.storage = storage;
        this.userManager = new UserManager(storage);
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTest();
            return;
        }

        UserMenu userMenu = new UserMenu();
        userMenu.autoLoad();
        userMenu.start();
    }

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

    private void loadUsers() {
        try {
            int userCount = storage.load();
            System.out.println("Loaded " + userCount + " users.");
        } catch (IOException ex) {
            System.out.println("Load failed: " + ex.getMessage());
        }
    }

    private void saveUsers() {
        try {
            int userCount = storage.save();
            System.out.println("Saved " + userCount + " users.");
        } catch (IOException ex) {
            System.out.println("Save failed: " + ex.getMessage());
        }
    }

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

    private void deleteUser() {
        String userId = readLine("User ID: ");
        System.out.println(userManager.deleteUser(userId).getMessage());
    }

    private void searchById() {
        String userId = readLine("User ID: ");
        printUserResult(userManager.searchById(userId));
    }

    private void searchByUsername() {
        String username = readLine("Username: ");
        printUserResult(userManager.searchByUsername(username));
    }

    private void editUser() {
        String userId = readLine("User ID: ");
        String username = readLine("New username: ");
        String name = readLine("New name: ");
        String bio = readLine("New bio: ");
        System.out.println(userManager.editUser(userId, username, name, bio).getMessage());
    }

    private void showAllUsers() {
        printUsers("All users", userManager.getAllUsers());
    }

    private void printUserResult(UserManager.UserOperationResult result) {
        System.out.println(result.getMessage());
        if (result.getUser() != null) {
            System.out.println(result.getUser());
        }
    }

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

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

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

    private static User requireUser(UserManager.UserOperationResult result, String testName) {
        require(result.isSuccess() && result.getUser() != null, testName);
        return result.getUser();
    }

    private static void require(boolean condition, String testName) {
        if (!condition) {
            throw new IllegalStateException("Self-test failed: " + testName);
        }
    }
}
