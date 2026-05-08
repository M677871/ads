
package features.social_graph;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/*
----------------
Class Description:
Represents the standalone console menu for testing social-graph features.

Main Responsibility:
Its main responsibility is to read commands from the user and call graph, follow, suggestion, and path-search components.

Important Data Members:
Important data members include the graph storage, graph, follow manager, suggestion engine, path finder, and scanner.

Project Role:
It fits into the overall project as a focused interface and self-test entry point for social features.
----------------
*/
public class SocialMenu {
    private final GraphStorage graphStorage;
    private final SocialGraph graph;
    private final FollowManager followManager;
    private final SuggestionEngine suggestionEngine;
    private final PathFinder pathFinder;
    private final Scanner scanner;

    /*
    ----------------
    Description:
    Creates a new SocialMenu object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new SocialMenu instance is created with its internal fields initialized.
    ----------------
    */
    public SocialMenu() {
        this(new GraphStorage(), new Scanner(System.in));
    }

    /*
    ----------------
    Description:
    Creates a new SocialMenu object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new SocialMenu instance is created with its internal fields initialized.
    ----------------
    */
    public SocialMenu(GraphStorage graphStorage, Scanner scanner) {
        this.graphStorage = graphStorage;
        this.graph = graphStorage.getGraph();
        this.followManager = new FollowManager(graph);
        this.suggestionEngine = new SuggestionEngine(graph);
        this.pathFinder = new PathFinder(graph);
        this.scanner = scanner;
    }

    /*
    ----------------
    Description:
    Starts the standalone social-graph menu or runs its self-test mode.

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

        SocialMenu socialMenu = new SocialMenu();
        socialMenu.autoLoad();
        socialMenu.start();
    }

    /*
    ----------------
    Description:
    Runs the interactive social-graph menu until the user exits.

    Pre-condition:
    The menu object should be fully constructed and the scanner should be available.

    Post-condition:
    Social-graph commands are processed until the loop ends.
    ----------------
    */
    public void start() {
        boolean running = true;

        while (running) {
            printMenu();
            String choice = readLine("Choose option: ");

            switch (choice) {
                case "1":
                    loadRelationships();
                    break;
                case "2":
                    saveRelationships();
                    break;
                case "3":
                    addUser();
                    break;
                case "4":
                    followUser();
                    break;
                case "5":
                    unfollowUser();
                    break;
                case "6":
                    showFollowing();
                    break;
                case "7":
                    showFollowers();
                    break;
                case "8":
                    suggestUsers();
                    break;
                case "9":
                    findShortestConnection();
                    break;
                case "10":
                    showGraph();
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
            int edgeCount = graphStorage.load();
            if (edgeCount > 0) {
                System.out.println("Loaded " + edgeCount + " follow relationships from "
                        + graphStorage.getFollowsFilePath() + ".");
            }
        } catch (IOException ex) {
            System.out.println("Could not load follows file: " + ex.getMessage());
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
        System.out.println("=== ConnectHub Social Graph ===");
        System.out.println("1. Load follow relationships");
        System.out.println("2. Save follow relationships");
        System.out.println("3. Add user ID to graph");
        System.out.println("4. Follow user");
        System.out.println("5. Unfollow user");
        System.out.println("6. Show users someone follows");
        System.out.println("7. Show followers of a user");
        System.out.println("8. Suggest users to follow");
        System.out.println("9. Find shortest connection");
        System.out.println("10. Show graph");
        System.out.println("0. Exit");
    }

    /*
    ----------------
    Description:
    Loads data needed by this social menu from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
    private void loadRelationships() {
        try {
            int edgeCount = graphStorage.load();
            System.out.println("Loaded " + edgeCount + " follow relationships.");
        } catch (IOException ex) {
            System.out.println("Load failed: " + ex.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Saves the current data managed by this social menu to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
    private void saveRelationships() {
        try {
            int edgeCount = graphStorage.save();
            System.out.println("Saved " + edgeCount + " follow relationships.");
        } catch (IOException ex) {
            System.out.println("Save failed: " + ex.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Adds the requested user to the data managed by this social menu.

    Pre-condition:
    Any required IDs or objects passed to the method should be valid.

    Post-condition:
    The requested user is stored or linked when the operation succeeds, and the result of the operation is returned.
    ----------------
    */
    private void addUser() {
        String userId = readLine("User ID: ");
        if (followManager.registerUser(userId)) {
            System.out.println("User added to graph.");
        } else {
            System.out.println("User ID is empty or already exists.");
        }
    }

    /*
    ----------------
    Description:
    Performs the follow user operation in the social graph.

    Pre-condition:
    The referenced user IDs should be provided and valid for the requested action.

    Post-condition:
    The follow relationship is updated when allowed, and the operation result is returned.
    ----------------
    */
    private void followUser() {
        String followerId = readLine("Follower user ID: ");
        String followeeId = readLine("User ID to follow: ");
        System.out.println(followManager.followUser(followerId, followeeId).getMessage());
    }

    /*
    ----------------
    Description:
    Performs the unfollow user operation in the social graph.

    Pre-condition:
    The referenced user IDs should be provided and valid for the requested action.

    Post-condition:
    The follow relationship is updated when allowed, and the operation result is returned.
    ----------------
    */
    private void unfollowUser() {
        String followerId = readLine("Follower user ID: ");
        String followeeId = readLine("User ID to unfollow: ");
        System.out.println(followManager.unfollowUser(followerId, followeeId).getMessage());
    }

    /*
    ----------------
    Description:
    Displays information needed for the show following step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void showFollowing() {
        String userId = readLine("User ID: ");
        List<String> following = followManager.getUsersFollowedBy(userId);
        printList("Following", following);
    }

    /*
    ----------------
    Description:
    Displays information needed for the show followers step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void showFollowers() {
        String userId = readLine("User ID: ");
        List<String> followers = followManager.getFollowersOf(userId);
        printList("Followers", followers);
    }

    /*
    ----------------
    Description:
    Performs the suggest users operation for this social menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void suggestUsers() {
        String userId = readLine("User ID: ");
        List<String> suggestions = suggestionEngine.suggestUsersToFollow(userId, 10);
        printList("Suggestions", suggestions);
    }

    /*
    ----------------
    Description:
    Performs the find shortest connection operation for this social menu.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    private void findShortestConnection() {
        String startUserId = readLine("Start user ID: ");
        String targetUserId = readLine("Target user ID: ");
        List<String> path = pathFinder.findShortestConnection(startUserId, targetUserId);

        if (path.isEmpty()) {
            System.out.println("No connection found.");
            return;
        }

        System.out.println("Shortest connection: " + String.join(" -> ", path));
        System.out.println("Distance: " + (path.size() - 1));
    }

    /*
    ----------------
    Description:
    Displays information needed for the show graph step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void showGraph() {
        Map<String, Set<String>> snapshot = graphStorage.snapshot();
        if (snapshot.isEmpty()) {
            System.out.println("Graph is empty.");
            return;
        }

        for (Map.Entry<String, Set<String>> entry : snapshot.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
        System.out.println("Users: " + graph.getUserCount() + ", follows: " + graph.getFollowCount());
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
    Displays information needed for the print list step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private static void printList(String title, List<String> values) {
        if (values.isEmpty()) {
            System.out.println(title + ": none");
            return;
        }
        System.out.println(title + ": " + String.join(", ", values));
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
        SocialGraph testGraph = new SocialGraph();
        FollowManager testFollowManager = new FollowManager(testGraph);
        SuggestionEngine testSuggestionEngine = new SuggestionEngine(testGraph);
        PathFinder testPathFinder = new PathFinder(testGraph);

        for (String userId : new String[]{"1", "2", "3", "4", "5", "6"}) {
            require(testFollowManager.registerUser(userId), "register user " + userId);
        }
        require(!testFollowManager.registerUser("1"), "reject duplicate user registration");
        require(!testFollowManager.registerUser("   "), "reject empty user registration");

        require(testFollowManager.followUser("1", "2").isSuccess(), "1 follows 2");
        require(testFollowManager.followUser("1", "3").isSuccess(), "1 follows 3");
        require(testFollowManager.followUser("2", "4").isSuccess(), "2 follows 4");
        require(testFollowManager.followUser("3", "4").isSuccess(), "3 follows 4");
        require(testFollowManager.followUser("4", "5").isSuccess(), "4 follows 5");
        require(testFollowManager.followUser("5", "6").isSuccess(), "5 follows 6");

        require(testFollowManager.followUser("1", "1").getStatus() == FollowManager.FollowStatus.SELF_FOLLOW,
                "reject self follow");
        require(testFollowManager.followUser("", "2").getStatus() == FollowManager.FollowStatus.INVALID_USER_ID,
                "reject empty follow user ID");
        require(testFollowManager.followUser("1", "2").getStatus() == FollowManager.FollowStatus.ALREADY_FOLLOWING,
                "reject duplicate follow");
        require(testFollowManager.followUser("1", "99").getStatus() == FollowManager.FollowStatus.USER_NOT_FOUND,
                "reject missing user");
        require(testFollowManager.unfollowUser("2", "5").getStatus() == FollowManager.FollowStatus.NOT_FOLLOWING,
                "reject missing relationship");

        require(testGraph.getFollowing("1").equals(Arrays.asList("2", "3")), "following list sorted");
        require(testGraph.getFollowers("4").equals(Arrays.asList("2", "3")), "followers list sorted");
        require(testSuggestionEngine.suggestUsersToFollow("1", 10).equals(Arrays.asList("4")),
                "suggest friend-of-friend once");
        require(testPathFinder.findShortestConnection("1", "6").equals(Arrays.asList("1", "2", "4", "5", "6")),
                "BFS shortest path");
        require(testPathFinder.getShortestDistance("1", "6") == 4, "BFS distance");
        require(testPathFinder.findShortestConnection("6", "1").isEmpty(), "directed graph has no reverse path");
        testPersistence(testGraph);

        require(testFollowManager.unfollowUser("1", "2").isSuccess(), "unfollow existing edge");
        require(!testGraph.isFollowing("1", "2"), "edge removed after unfollow");
        require(testFollowManager.deleteUser("4"), "delete user removes node");
        require(!testGraph.userExists("4"), "deleted user no longer exists");
        require(!testGraph.isFollowing("3", "4"), "delete user removes incoming edge");
        require(!testGraph.getFollowers("5").contains("4"), "delete user removes outgoing edge");

        System.out.println("Social graph self-test passed.");
    }

    /*
    ----------------
    Description:
    Performs the test persistence operation for this social menu.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private static void testPersistence(SocialGraph sourceGraph) {
        Path tempFile = null;
        try {
            tempFile = Files.createTempFile("connecthub-follows-", ".txt");
            GraphFileHandler fileHandler = new GraphFileHandler();
            int savedEdges = fileHandler.saveToFile(tempFile, sourceGraph);

            SocialGraph loadedGraph = new SocialGraph();
            int loadedEdges = fileHandler.loadFromFile(tempFile, loadedGraph);

            require(savedEdges == sourceGraph.getFollowCount(), "save edge count");
            require(loadedEdges == savedEdges, "load edge count");
            require(loadedGraph.getAdjacencySnapshot().equals(sourceGraph.getAdjacencySnapshot()),
                    "persistence round trip");
        } catch (IOException ex) {
            throw new IllegalStateException("Self-test failed: persistence threw " + ex.getMessage(), ex);
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                    // Temp cleanup failure does not change graph correctness.
                }
            }
        }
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
