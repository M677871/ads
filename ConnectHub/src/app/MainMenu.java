
package app;

import core.models.Comment;
import core.models.Post;
import core.models.User;
import core.utils.InputValidator;
import features.feed.FeedGenerator;
import features.feed.FeedSorter;
import features.posts_and_hashtags.CommentManager;
import features.posts_and_hashtags.HashtagIndex;
import features.posts_and_hashtags.PostManager;
import features.posts_and_hashtags.PostStorage;
import features.posts_and_hashtags.TrendingAnalyzer;
import features.social_graph.FollowManager;
import features.social_graph.GraphStorage;
import features.social_graph.PathFinder;
import features.social_graph.SocialGraph;
import features.social_graph.SuggestionEngine;
import features.user_management.UserManager;
import features.user_management.UserStorage;

import java.io.Console;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/*
----------------
Class Description:
Represents the main console interface that ties together all project features.

Main Responsibility:
Its main responsibility is to read user choices, call the correct managers, and display results.

Important Data Members:
Important data members include the storage objects, feature managers, feed tools, session manager, scanner, and dirty state flag.

Project Role:
It fits into the overall project as the top-level coordinator for users, posts, hashtags, feeds, and the social graph.
----------------
*/
public class MainMenu {
    private static final String SAMPLE_DEMO_PASSWORD = "DemoPass!2026";

    private final UserStorage userStorage;
    private final UserManager userManager;
    private final GraphStorage graphStorage;
    private final SocialGraph socialGraph;
    private final FollowManager followManager;
    private final SuggestionEngine suggestionEngine;
    private final PathFinder pathFinder;
    private final PostStorage postStorage;
    private final PostManager postManager;
    private final CommentManager commentManager;
    private final TrendingAnalyzer trendingAnalyzer;
    private final FeedGenerator feedGenerator;
    private final FeedSorter feedSorter;
    private final SessionManager sessionManager;
    private final Scanner scanner;
    private final boolean useConsoleForPasswords;
    private boolean dataLoaded;
    private boolean dirty;

    /*
    ----------------
    Description:
    Creates a new MainMenu object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new MainMenu instance is created with its internal fields initialized.
    ----------------
    */
    public MainMenu() {
        this(new UserStorage(), new GraphStorage(), new PostStorage(), new Scanner(System.in), true);
    }

    /*
    ----------------
    Description:
    Creates a new MainMenu object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new MainMenu instance is created with its internal fields initialized.
    ----------------
    */
    public MainMenu(UserStorage userStorage, GraphStorage graphStorage, PostStorage postStorage, Scanner scanner) {
        this(userStorage, graphStorage, postStorage, scanner, false);
    }

    /*
    ----------------
    Description:
    Creates a new MainMenu object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new MainMenu instance is created with its internal fields initialized.
    ----------------
    */
    private MainMenu(UserStorage userStorage, GraphStorage graphStorage, PostStorage postStorage, Scanner scanner,
            boolean useConsoleForPasswords) {
        this.userStorage = userStorage;
        this.userManager = new UserManager(userStorage);
        this.graphStorage = graphStorage;
        this.socialGraph = graphStorage.getGraph();
        this.followManager = new FollowManager(socialGraph);
        this.suggestionEngine = new SuggestionEngine(socialGraph);
        this.pathFinder = new PathFinder(socialGraph);
        this.postStorage = postStorage;
        this.postManager = new PostManager(postStorage);
        this.commentManager = new CommentManager(postManager, postStorage);
        this.trendingAnalyzer = new TrendingAnalyzer(postStorage);
        this.feedSorter = new FeedSorter();
        this.feedGenerator = new FeedGenerator(postStorage, socialGraph, feedSorter);
        this.sessionManager = new SessionManager();
        this.scanner = scanner;
        this.useConsoleForPasswords = useConsoleForPasswords;
        this.dataLoaded = false;
        this.dirty = false;
    }

    /*
    ----------------
    Description:
    Starts the main ConnectHub menu from the command line.

    Pre-condition:
    None.

    Post-condition:
    A MainMenu object is created and the interactive program flow begins.
    ----------------
    */
    public static void main(String[] args) {
        new MainMenu().start();
    }

    /*
    ----------------
    Description:
    Runs the main application loop and responds to the user's menu choices.

    Pre-condition:
    The menu object should be fully constructed and the scanner should be available.

    Post-condition:
    Menu actions are performed until the user chooses to exit.
    ----------------
    */
    public void start() {
        autoLoadData();

        boolean running = true;
        while (running) {
            printHeader();
            printMenu();
            int choice = readMenuChoice();

            switch (choice) {
                case 1:
                    loadSampleDemoData();
                    break;
                case 2:
                    registerNewUser();
                    break;
                case 3:
                    loginOrSelectUser();
                    break;
                case 4:
                    viewCurrentUserProfile();
                    break;
                case 5:
                    searchUser();
                    break;
                case 6:
                    followUser();
                    break;
                case 7:
                    unfollowUser();
                    break;
                case 8:
                    createPost();
                    break;
                case 9:
                    deletePost();
                    break;
                case 10:
                    likePost();
                    break;
                case 11:
                    commentOnPost();
                    break;
                case 12:
                    searchPostsByHashtag();
                    break;
                case 13:
                    viewTrendingHashtags();
                    break;
                case 14:
                    viewFeedNewest();
                    break;
                case 15:
                    viewFeedMostLiked();
                    break;
                case 16:
                    showFriendSuggestions();
                    break;
                case 17:
                    showShortestConnection();
                    break;
                case 18:
                    displayAllUsers();
                    break;
                case 19:
                    displayAllPosts();
                    break;
                case 20:
                    saveData();
                    break;
                case 21:
                    logoutCurrentUser();
                    break;
                case 0:
                    running = !handleExit();
                    break;
                default:
                    System.out.println("Please choose a valid menu number.");
            }
        }
    }

    /*
    ----------------
    Description:
    Automatically performs the startup step named auto load data.

    Pre-condition:
    Any required files or helpers should be available if data is expected to load.

    Post-condition:
    Startup work is attempted and the object state is updated to reflect the result.
    ----------------
    */
    private void autoLoadData() {
        if (dataLoaded) {
            return;
        }

        int loadedUsers = 0;
        int loadedPosts = 0;
        int loadedFollows = 0;

        try {
            loadedUsers = userStorage.load();
        } catch (IOException ex) {
            System.out.println("Could not load users: " + ex.getMessage());
        }

        try {
            loadedPosts = postStorage.load();
        } catch (IOException ex) {
            System.out.println("Could not load posts: " + ex.getMessage());
        }

        try {
            loadedFollows = graphStorage.load();
        } catch (IOException ex) {
            System.out.println("Could not load follows: " + ex.getMessage());
        }

        synchronizeGraphUsers();
        dataLoaded = true;
        dirty = false;

        System.out.println("Loaded data summary: " + loadedUsers + " users, "
                + loadedPosts + " posts, " + loadedFollows + " follow relationships.");
    }

    /*
    ----------------
    Description:
    Displays information needed for the print header step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void printHeader() {
        System.out.println();
        System.out.println("===== " + AppConfig.APP_TITLE + " =====");
        if (sessionManager.hasCurrentUser()) {
            User currentUser = sessionManager.getCurrentUser();
            System.out.println("Current user: " + formatUserSummary(currentUser));
        } else {
            System.out.println("Current user: none");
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
        System.out.println("1. Load Sample Demo Data");
        System.out.println("2. Register New User");
        System.out.println("3. Login");
        System.out.println("4. View Current User Profile");
        System.out.println("5. Search User");
        System.out.println("6. Follow User");
        System.out.println("7. Unfollow User");
        System.out.println("8. Create Post");
        System.out.println("9. Delete Post");
        System.out.println("10. Like Post");
        System.out.println("11. Comment on Post");
        System.out.println("12. Search Posts by Hashtag");
        System.out.println("13. View Trending Hashtags");
        System.out.println("14. View Feed - Newest");
        System.out.println("15. View Feed - Most Liked");
        System.out.println("16. Friend Suggestions");
        System.out.println("17. Shortest Connection Between Users");
        System.out.println("18. Display All Users");
        System.out.println("19. Display All Posts");
        System.out.println("20. Save Data");
        System.out.println("21. Logout");
        System.out.println("0. Exit");
    }

    /*
    ----------------
    Description:
    Loads data needed by this main menu from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
    private void loadSampleDemoData() {
        if (hasAnyData() && !confirm("Load demo data and replace current in-memory data?")) {
            System.out.println("Sample demo data load cancelled.");
            return;
        }

        clearAllData();

        Map<String, User> usersByUsername = new LinkedHashMap<>();
        usersByUsername.put("yasser", createSampleUser("yasser", "Yasser Haddad",
                "Backend integration and demo owner"));
        usersByUsername.put("lina", createSampleUser("lina", "Lina Saab",
                "Loves clean APIs and #backend design"));
        usersByUsername.put("omar", createSampleUser("omar", "Omar Fares",
                "Graphs, BFS, and connectivity fan"));
        usersByUsername.put("maya", createSampleUser("maya", "Maya Nader",
                "Posts about #ads and #algorithms"));
        usersByUsername.put("karim", createSampleUser("karim", "Karim Issa",
                "Exploring feeds, hashtags, and sorting"));

        createFollow(usersByUsername, "yasser", "lina");
        createFollow(usersByUsername, "yasser", "omar");
        createFollow(usersByUsername, "lina", "maya");
        createFollow(usersByUsername, "lina", "karim");
        createFollow(usersByUsername, "omar", "maya");
        createFollow(usersByUsername, "maya", "karim");
        createFollow(usersByUsername, "karim", "yasser");

        Post post1 = createSamplePost(usersByUsername, "yasser",
                "Building the console app for our #cpp-inspired #ads backend demo.");
        Post post2 = createSamplePost(usersByUsername, "lina",
                "Today I connected file storage with the #backend and #java modules.");
        Post post3 = createSamplePost(usersByUsername, "omar",
                "A BFS path makes shortest connection queries easy. #graphs #algorithms");
        Post post4 = createSamplePost(usersByUsername, "maya",
                "Trending hashtags are great for the #demo and #graphs walkthrough.");
        Post post5 = createSamplePost(usersByUsername, "karim",
                "Sorting the feed by likes versus time shows different insights. #feed #backend");

        likeSamplePost(post1, usersByUsername, "lina");
        likeSamplePost(post1, usersByUsername, "omar");
        likeSamplePost(post2, usersByUsername, "yasser");
        likeSamplePost(post2, usersByUsername, "maya");
        likeSamplePost(post3, usersByUsername, "yasser");
        likeSamplePost(post4, usersByUsername, "lina");
        likeSamplePost(post4, usersByUsername, "karim");
        likeSamplePost(post5, usersByUsername, "maya");

        addSampleComment(post1, usersByUsername, "lina", "Nice use of hashtags for the presentation.");
        addSampleComment(post3, usersByUsername, "maya", "This is perfect for the BFS demo step.");
        addSampleComment(post4, usersByUsername, "yasser", "We can show this in trending hashtags.");

        sessionManager.login(usersByUsername.get("yasser"));
        dirty = true;

        System.out.println("Sample demo data loaded: " + userStorage.size() + " users, "
                + postStorage.size() + " posts, " + socialGraph.getFollowCount() + " follows.");
        System.out.println("Demo accounts use password: " + SAMPLE_DEMO_PASSWORD);
    }

    /*
    ----------------
    Description:
    Performs the register new user operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void registerNewUser() {
        String username = readRequiredLine("Username: ");
        if (userStorage.containsUsername(username)) {
            System.out.println("Username '" + username.trim()
                    + "' is already registered. Choose another username.");
            return;
        }
        String name = readRequiredLine("Name: ");
        String bio = readLine("Bio: ");
        String password = readPassword("Password: ");
        String confirmPassword = readPassword("Confirm password: ");
        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match. Registration cancelled.");
            return;
        }

        UserManager.UserOperationResult result = userManager.createUser(username, name, bio, password);
        System.out.println(result.getMessage());

        if (!result.isSuccess() || result.getUser() == null) {
            return;
        }

        followManager.registerUser(result.getUser().getId());
        sessionManager.login(result.getUser());
        dirty = true;

        System.out.println("Logged in as " + result.getUser().getUsername() + ".");
    }

    /*
    ----------------
    Description:
    Performs the login or select user operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void loginOrSelectUser() {
        List<User> users = sortedUsers();
        if (users.isEmpty()) {
            System.out.println("No users found. Register a user or load sample data first.");
            return;
        }

        String query = readRequiredLine("Enter username or user ID: ");
        String password = readPassword("Password: ");

        UserManager.UserOperationResult result = userManager.authenticate(query, password);
        if (!result.isSuccess() || result.getUser() == null) {
            System.out.println(result.getMessage());
            return;
        }

        User user = result.getUser();
        sessionManager.login(user);
        System.out.println("Logged in as " + formatUserSummary(user) + ".");
    }

    /*
    ----------------
    Description:
    Performs the logout current user operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void logoutCurrentUser() {
        if (!sessionManager.hasCurrentUser()) {
            System.out.println("No user is currently logged in.");
            return;
        }

        User currentUser = sessionManager.getCurrentUser();
        sessionManager.logout();
        System.out.println("Logged out " + formatUserSummary(currentUser) + ".");
    }

    /*
    ----------------
    Description:
    Performs the view current user profile operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void viewCurrentUserProfile() {
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }
        printUserProfile(currentUser);
    }

    /*
    ----------------
    Description:
    Performs the search user operation for this main menu.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    private void searchUser() {
        if (userStorage.size() == 0) {
            System.out.println("No users available.");
            return;
        }

        String query = readRequiredLine("Search by username or user ID: ");
        User user = findUser(query);
        if (user == null) {
            System.out.println("User not found.");
            return;
        }
        printUserProfile(user);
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
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }

        String query = readRequiredLine("Follow username or user ID: ");
        User targetUser = findUser(query);
        if (targetUser == null) {
            System.out.println("Target user not found.");
            return;
        }

        FollowManager.FollowOperationResult result =
                followManager.followUser(currentUser.getId(), targetUser.getId());
        System.out.println(result.getMessage());
        if (result.isSuccess()) {
            dirty = true;
        }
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
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }

        String query = readRequiredLine("Unfollow username or user ID: ");
        User targetUser = findUser(query);
        if (targetUser == null) {
            System.out.println("Target user not found.");
            return;
        }

        FollowManager.FollowOperationResult result =
                followManager.unfollowUser(currentUser.getId(), targetUser.getId());
        System.out.println(result.getMessage());
        if (result.isSuccess()) {
            dirty = true;
        }
    }

    /*
    ----------------
    Description:
    Creates the requested post using the rules of this main menu.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new post is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
    private void createPost() {
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }

        String content = readRequiredLine("Post content: ");
        PostManager.PostOperationResult result = postManager.createPost(currentUser.getId(), content);
        System.out.println(result.getMessage());
        if (result.isSuccess()) {
            dirty = true;
        }
    }

    /*
    ----------------
    Description:
    Deletes the requested post through this main menu.

    Pre-condition:
    The target item should exist if a successful delete is expected.

    Post-condition:
    The target post is removed when it is found, and the operation result is returned.
    ----------------
    */
    private void deletePost() {
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }

        List<Post> ownPosts = postStorage.getPostsByUserId(currentUser.getId());
        if (ownPosts.isEmpty()) {
            System.out.println("You do not have any posts to delete.");
            return;
        }

        printPosts("Your posts", feedSorter.sortByNewest(ownPosts, ownPosts.size()));
        String postId = readRequiredLine("Post ID to delete: ");
        Post post = postStorage.getPostById(postId);
        if (post == null) {
            System.out.println("Post not found.");
            return;
        }
        if (!currentUser.getId().equals(post.getUserId())) {
            System.out.println("You can only delete your own posts.");
            return;
        }

        PostManager.PostOperationResult result = postManager.deletePost(postId);
        System.out.println(result.getMessage());
        if (result.isSuccess()) {
            dirty = true;
        }
    }

    /*
    ----------------
    Description:
    Performs the like post operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void likePost() {
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }

        if (postStorage.size() == 0) {
            System.out.println("No posts available.");
            return;
        }

        printPosts("All posts", feedSorter.sortByNewest(postStorage.getAllPosts(), postStorage.size()));
        String postId = readRequiredLine("Post ID to like: ");
        PostManager.PostOperationResult result = postManager.likePost(postId, currentUser.getId());
        System.out.println(result.getMessage());
        if (result.isSuccess()) {
            dirty = true;
        }
    }

    /*
    ----------------
    Description:
    Performs the comment on post operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void commentOnPost() {
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }

        if (postStorage.size() == 0) {
            System.out.println("No posts available.");
            return;
        }

        printPosts("All posts", feedSorter.sortByNewest(postStorage.getAllPosts(), postStorage.size()));
        String postId = readRequiredLine("Post ID to comment on: ");
        String content = readRequiredLine("Comment: ");

        PostManager.PostOperationResult result = commentManager.addComment(postId, currentUser.getId(), content);
        System.out.println(result.getMessage());
        if (result.isSuccess()) {
            dirty = true;
        }
    }

    /*
    ----------------
    Description:
    Performs the search posts by hashtag operation for this main menu.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    private void searchPostsByHashtag() {
        if (postStorage.size() == 0) {
            System.out.println("No posts available.");
            return;
        }

        String hashtag = readRequiredLine("Hashtag: ");
        String normalizedHashtag = HashtagIndex.normalizeHashtag(hashtag);
        List<Post> posts = postManager.searchByHashtag(hashtag);
        printPosts("Posts for " + normalizedHashtag, feedSorter.sortByNewest(posts, posts.size()));
    }

    /*
    ----------------
    Description:
    Performs the view trending hashtags operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void viewTrendingHashtags() {
        List<TrendingAnalyzer.HashtagTrend> trends =
                trendingAnalyzer.getTrendingHashtags(AppConfig.DEFAULT_TRENDING_LIMIT);
        if (trends.isEmpty()) {
            System.out.println("No hashtags found.");
            return;
        }

        System.out.println("Trending hashtags:");
        int rank = 1;
        for (TrendingAnalyzer.HashtagTrend trend : trends) {
            System.out.println(rank + ". " + trend.getHashtag() + " - " + trend.getPostCount() + " posts");
            rank++;
        }
    }

    /*
    ----------------
    Description:
    Performs the view feed newest operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void viewFeedNewest() {
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }

        List<Post> feed = feedGenerator.generateNewestFeed(currentUser.getId(), AppConfig.DEFAULT_FEED_LIMIT);
        printPosts("Feed sorted by newest", feed);
    }

    /*
    ----------------
    Description:
    Performs the view feed most liked operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void viewFeedMostLiked() {
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }

        List<Post> feed = feedGenerator.generateMostLikedFeed(currentUser.getId(), AppConfig.DEFAULT_FEED_LIMIT);
        printPosts("Feed sorted by most liked", feed);
    }

    /*
    ----------------
    Description:
    Displays information needed for the show friend suggestions step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void showFriendSuggestions() {
        User currentUser = requireLoggedInUser();
        if (currentUser == null) {
            return;
        }

        List<String> suggestionIds = suggestionEngine.suggestUsersToFollow(
                currentUser.getId(), AppConfig.DEFAULT_SUGGESTION_LIMIT);
        if (suggestionIds.isEmpty()) {
            System.out.println("No friend suggestions found right now.");
            return;
        }

        System.out.println("Friend suggestions:");
        for (String suggestionId : suggestionIds) {
            System.out.println("- " + formatUserById(suggestionId));
        }
    }

    /*
    ----------------
    Description:
    Displays information needed for the show shortest connection step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void showShortestConnection() {
        if (userStorage.size() == 0) {
            System.out.println("No users available.");
            return;
        }

        String startInput = readLine("Start username/user ID (leave blank for current user): ");
        User startUser = InputValidator.isBlank(startInput) ? requireLoggedInUser() : findUser(startInput);
        if (startUser == null) {
            System.out.println("Start user not found.");
            return;
        }

        String targetInput = readRequiredLine("Target username or user ID: ");
        User targetUser = findUser(targetInput);
        if (targetUser == null) {
            System.out.println("Target user not found.");
            return;
        }

        List<String> path = pathFinder.findShortestConnection(startUser.getId(), targetUser.getId());
        if (path.isEmpty()) {
            System.out.println("No connection found between those users.");
            return;
        }

        List<String> labels = new ArrayList<>();
        for (String userId : path) {
            labels.add(formatUserById(userId));
        }

        System.out.println("Shortest connection:");
        System.out.println(String.join(" -> ", labels));
        System.out.println("Distance: " + (path.size() - 1));
    }

    /*
    ----------------
    Description:
    Displays information needed for the display all users step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void displayAllUsers() {
        List<User> users = sortedUsers();
        if (users.isEmpty()) {
            System.out.println("No users available.");
            return;
        }

        System.out.println("All users:");
        for (User user : users) {
            int postCount = postStorage.getPostsByUserId(user.getId()).size();
            int followerCount = socialGraph.getFollowers(user.getId()).size();
            int followingCount = socialGraph.getFollowing(user.getId()).size();
            System.out.println("- " + formatUserSummary(user)
                    + " | posts: " + postCount
                    + " | followers: " + followerCount
                    + " | following: " + followingCount);
        }
    }

    /*
    ----------------
    Description:
    Displays information needed for the display all posts step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void displayAllPosts() {
        List<Post> posts = feedSorter.sortByNewest(postStorage.getAllPosts(), postStorage.size());
        printPosts("All posts", posts);
    }

    /*
    ----------------
    Description:
    Saves the current data managed by this main menu to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
    private void saveData() {
        try {
            int savedUsers = userStorage.save();
            int savedPosts = postStorage.save();
            int savedFollows = graphStorage.save();
            dirty = false;
            System.out.println("Saved " + savedUsers + " users, " + savedPosts
                    + " posts, and " + savedFollows + " follow relationships.");
        } catch (IOException ex) {
            System.out.println("Save failed: " + ex.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Handles the exit action for this class.

    Pre-condition:
    Any required state for the action should already be available.

    Post-condition:
    The requested action is processed and any resulting value is returned.
    ----------------
    */
    private boolean handleExit() {
        if (dirty && confirm("Save data before exiting?")) {
            saveData();
        }
        System.out.println("Exiting ConnectHub.");
        return true;
    }

    /*
    ----------------
    Description:
    Displays information needed for the print user profile step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void printUserProfile(User user) {
        List<String> followerIds = socialGraph.getFollowers(user.getId());
        List<String> followingIds = socialGraph.getFollowing(user.getId());
        List<Post> userPosts = feedSorter.sortByNewest(postStorage.getPostsByUserId(user.getId()),
                postStorage.getPostsByUserId(user.getId()).size());

        System.out.println("User profile:");
        System.out.println("ID: " + user.getId());
        System.out.println("Username: @" + user.getUsername());
        System.out.println("Name: " + user.getName());
        System.out.println("Bio: " + user.getBio());
        System.out.println("Followers: " + followerIds.size() + formatUserListSuffix(followerIds));
        System.out.println("Following: " + followingIds.size() + formatUserListSuffix(followingIds));
        System.out.println("Posts: " + userPosts.size());

        if (userPosts.isEmpty()) {
            System.out.println("Recent posts: none");
            return;
        }

        System.out.println("Recent posts:");
        for (Post post : userPosts) {
            System.out.println("- " + post.getId() + " | likes " + post.getLikeCount()
                    + " | " + post.getContent());
        }
    }

    /*
    ----------------
    Description:
    Displays information needed for the print posts step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void printPosts(String title, List<Post> posts) {
        if (posts.isEmpty()) {
            System.out.println(title + ": none");
            return;
        }

        System.out.println(title + ":");
        for (Post post : posts) {
            System.out.println("- " + post.getId()
                    + " | " + formatUserById(post.getUserId())
                    + " | likes " + post.getLikeCount()
                    + " | " + post.getCreatedAt()
                    + " | " + post.getContent());
            for (Comment comment : post.getComments()) {
                System.out.println("  comment " + comment.getId()
                        + " by " + formatUserById(comment.getUserId())
                        + ": " + comment.getContent());
            }
        }
    }

    /*
    ----------------
    Description:
    Performs the synchronize graph users operation for this main menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void synchronizeGraphUsers() {
        for (User user : userStorage.getAllUsers()) {
            followManager.registerUser(user.getId());
        }
    }

    /*
    ----------------
    Description:
    Clears the data currently stored in this main menu.

    Pre-condition:
    None.

    Post-condition:
    The relevant in-memory collections are emptied.
    ----------------
    */
    private void clearAllData() {
        userStorage.clear();
        postStorage.clear();
        socialGraph.clear();
        sessionManager.logout();
        dataLoaded = true;
        dirty = false;
    }

    /*
    ----------------
    Description:
    Creates the requested sample user using the rules of this main menu.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new sample user is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
    private User createSampleUser(String username, String name, String bio) {
        UserManager.UserOperationResult result =
                userManager.createUser(username, name, bio, SAMPLE_DEMO_PASSWORD);
        if (!result.isSuccess() || result.getUser() == null) {
            throw new IllegalStateException("Failed to create sample user " + username + ": " + result.getMessage());
        }
        followManager.registerUser(result.getUser().getId());
        return result.getUser();
    }

    /*
    ----------------
    Description:
    Creates the requested follow using the rules of this main menu.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new follow is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
    private void createFollow(Map<String, User> usersByUsername, String followerUsername, String followeeUsername) {
        User follower = usersByUsername.get(followerUsername);
        User followee = usersByUsername.get(followeeUsername);
        if (follower == null || followee == null) {
            throw new IllegalStateException("Missing sample users for follow relationship.");
        }

        FollowManager.FollowOperationResult result = followManager.followUser(follower.getId(), followee.getId());
        if (!result.isSuccess()) {
            throw new IllegalStateException("Failed sample follow: " + result.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Creates the requested sample post using the rules of this main menu.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new sample post is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
    private Post createSamplePost(Map<String, User> usersByUsername, String authorUsername, String content) {
        User author = usersByUsername.get(authorUsername);
        if (author == null) {
            throw new IllegalStateException("Missing sample author " + authorUsername);
        }

        PostManager.PostOperationResult result = postManager.createPost(author.getId(), content);
        if (!result.isSuccess() || result.getPost() == null) {
            throw new IllegalStateException("Failed to create sample post for " + authorUsername);
        }
        return result.getPost();
    }

    /*
    ----------------
    Description:
    Performs the like sample post operation for this main menu.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void likeSamplePost(Post post, Map<String, User> usersByUsername, String username) {
        User user = usersByUsername.get(username);
        if (post == null || user == null) {
            throw new IllegalStateException("Invalid sample like setup.");
        }

        PostManager.PostOperationResult result = postManager.likePost(post.getId(), user.getId());
        if (!result.isSuccess()) {
            throw new IllegalStateException("Failed sample like: " + result.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Adds the requested sample comment to the data managed by this main menu.

    Pre-condition:
    Any required IDs or objects passed to the method should be valid.

    Post-condition:
    The requested sample comment is stored or linked when the operation succeeds, and the result of the operation is returned.
    ----------------
    */
    private void addSampleComment(Post post, Map<String, User> usersByUsername, String username, String content) {
        User user = usersByUsername.get(username);
        if (post == null || user == null) {
            throw new IllegalStateException("Invalid sample comment setup.");
        }

        PostManager.PostOperationResult result = commentManager.addComment(post.getId(), user.getId(), content);
        if (!result.isSuccess()) {
            throw new IllegalStateException("Failed sample comment: " + result.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by has any data.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    private boolean hasAnyData() {
        return userStorage.size() > 0 || postStorage.size() > 0 || socialGraph.getUserCount() > 0;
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
    private User requireLoggedInUser() {
        if (sessionManager.hasCurrentUser()) {
            return sessionManager.getCurrentUser();
        }

        System.out.println("Please login first.");
        return null;
    }

    /*
    ----------------
    Description:
    Performs the find user operation for this main menu.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    private User findUser(String query) {
        if (InputValidator.isBlank(query)) {
            return null;
        }

        UserManager.UserOperationResult usernameResult = userManager.searchByUsername(query);
        if (usernameResult.isSuccess()) {
            return usernameResult.getUser();
        }

        UserManager.UserOperationResult idResult = userManager.searchById(query);
        return idResult.isSuccess() ? idResult.getUser() : null;
    }

    /*
    ----------------
    Description:
    Sorts data according to the ed users rule used by this class.

    Pre-condition:
    The provided collection should be available for sorting.

    Post-condition:
    Returns sorted results without changing the intended meaning of the stored data.
    ----------------
    */
    private List<User> sortedUsers() {
        List<User> users = new ArrayList<>(userManager.getAllUsers());
        users.sort(Comparator.comparing(User::getUsername, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(User::getId));
        return users;
    }

    /*
    ----------------
    Description:
    Formats data into a display-friendly string for this main menu.

    Pre-condition:
    The provided values should be available for formatting.

    Post-condition:
    Returns a string representation of the supplied data.
    ----------------
    */
    private String formatUserSummary(User user) {
        return user.getName() + " (@" + user.getUsername() + ", " + user.getId() + ")";
    }

    /*
    ----------------
    Description:
    Formats data into a display-friendly string for this main menu.

    Pre-condition:
    The provided values should be available for formatting.

    Post-condition:
    Returns a string representation of the supplied data.
    ----------------
    */
    private String formatUserById(String userId) {
        User user = userStorage.getUserById(userId);
        if (user == null) {
            return userId;
        }
        return user.getName() + " (@" + user.getUsername() + ")";
    }

    /*
    ----------------
    Description:
    Formats data into a display-friendly string for this main menu.

    Pre-condition:
    The provided values should be available for formatting.

    Post-condition:
    Returns a string representation of the supplied data.
    ----------------
    */
    private String formatUserListSuffix(List<String> userIds) {
        if (userIds.isEmpty()) {
            return "";
        }

        List<String> names = new ArrayList<>();
        for (String userId : userIds) {
            names.add(formatUserById(userId));
        }
        return " -> " + String.join(", ", names);
    }

    /*
    ----------------
    Description:
    Reads input needed for the read menu choice step.

    Pre-condition:
    The scanner or console input source should be available.

    Post-condition:
    A value is read, normalized if needed, and returned to the caller.
    ----------------
    */
    private int readMenuChoice() {
        while (true) {
            String rawChoice = readLine("Choose option: ");
            if (InputValidator.isIntInRange(rawChoice, AppConfig.MENU_MIN_OPTION, AppConfig.MENU_MAX_OPTION)) {
                return InputValidator.tryParseInt(rawChoice);
            }
            System.out.println("Please enter a number from "
                    + AppConfig.MENU_MIN_OPTION + " to " + AppConfig.MENU_MAX_OPTION + ".");
        }
    }

    /*
    ----------------
    Description:
    Performs the confirm operation for this main menu.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private boolean confirm(String prompt) {
        while (true) {
            String answer = readLine(prompt + " (y/n): ");
            if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n") || answer.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Please answer with y or n.");
        }
    }

    /*
    ----------------
    Description:
    Reads input needed for the read required line step.

    Pre-condition:
    The scanner or console input source should be available.

    Post-condition:
    A value is read, normalized if needed, and returned to the caller.
    ----------------
    */
    private String readRequiredLine(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!InputValidator.isBlank(value)) {
                return value.trim();
            }
            System.out.println("Input cannot be empty.");
        }
    }

    /*
    ----------------
    Description:
    Reads input needed for the read password step.

    Pre-condition:
    The scanner or console input source should be available.

    Post-condition:
    A value is read, normalized if needed, and returned to the caller.
    ----------------
    */
    private String readPassword(String prompt) {
        if (!useConsoleForPasswords) {
            return readRequiredLine(prompt);
        }

        Console console = System.console();
        if (console == null) {
            return readRequiredLine(prompt);
        }

        char[] passwordChars = console.readPassword(prompt);
        if (passwordChars == null) {
            return "";
        }

        try {
            return new String(passwordChars);
        } finally {
            Arrays.fill(passwordChars, '\0');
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
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }
}
