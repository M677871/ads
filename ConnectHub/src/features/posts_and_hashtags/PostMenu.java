
package features.posts_and_hashtags;

import core.models.Comment;
import core.models.Post;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/*
----------------
Class Description:
Represents the standalone console menu for testing posts and hashtags.

Main Responsibility:
Its main responsibility is to read commands from the user and call the post-related managers and storage.

Important Data Members:
Important data members include the post storage, post manager, comment manager, trending analyzer, and scanner.

Project Role:
It fits into the overall project as a focused interface and self-test entry point for post features.
----------------
*/
public class PostMenu {
    private final PostStorage storage;
    private final PostManager postManager;
    private final CommentManager commentManager;
    private final TrendingAnalyzer trendingAnalyzer;
    private final Scanner scanner;

    /*
    ----------------
    Description:
    Creates a new PostMenu object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new PostMenu instance is created with its internal fields initialized.
    ----------------
    */
    public PostMenu() {
        this(new PostStorage(), new Scanner(System.in));
    }

    /*
    ----------------
    Description:
    Creates a new PostMenu object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new PostMenu instance is created with its internal fields initialized.
    ----------------
    */
    public PostMenu(PostStorage storage, Scanner scanner) {
        this.storage = storage;
        this.postManager = new PostManager(storage);
        this.commentManager = new CommentManager(postManager, storage);
        this.trendingAnalyzer = new TrendingAnalyzer(storage);
        this.scanner = scanner;
    }

    /*
    ----------------
    Description:
    Starts the standalone posts-and-hashtags menu or runs its self-test mode.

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

        PostMenu postMenu = new PostMenu();
        postMenu.autoLoad();
        postMenu.start();
    }

    /*
    ----------------
    Description:
    Runs the interactive posts-and-hashtags menu until the user exits.

    Pre-condition:
    The menu object should be fully constructed and the scanner should be available.

    Post-condition:
    Post-related commands are processed until the loop ends.
    ----------------
    */
    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose option: ");

            switch (choice) {
                case "1":
                    loadPosts();
                    break;
                case "2":
                    savePosts();
                    break;
                case "3":
                    createPost();
                    break;
                case "4":
                    deletePost();
                    break;
                case "5":
                    likePost();
                    break;
                case "6":
                    addComment();
                    break;
                case "7":
                    searchByHashtag();
                    break;
                case "8":
                    showTrendingHashtags();
                    break;
                case "9":
                    showMostLikedPosts();
                    break;
                case "10":
                    showAllPosts();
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
            int postCount = storage.load();
            if (postCount > 0) {
                System.out.println("Loaded " + postCount + " posts from " + storage.getPostsFilePath() + ".");
            }
        } catch (IOException ex) {
            System.out.println("Could not load posts file: " + ex.getMessage());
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
        System.out.println("=== ConnectHub Posts and Hashtags ===");
        System.out.println("1. Load posts");
        System.out.println("2. Save posts");
        System.out.println("3. Create post");
        System.out.println("4. Delete post");
        System.out.println("5. Like post");
        System.out.println("6. Add comment");
        System.out.println("7. Search posts by hashtag");
        System.out.println("8. Show trending hashtags");
        System.out.println("9. Show most liked posts");
        System.out.println("10. Show all posts");
        System.out.println("0. Exit");
    }

    /*
    ----------------
    Description:
    Loads data needed by this post menu from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
    private void loadPosts() {
        try {
            int postCount = storage.load();
            System.out.println("Loaded " + postCount + " posts.");
        } catch (IOException ex) {
            System.out.println("Load failed: " + ex.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Saves the current data managed by this post menu to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
    private void savePosts() {
        try {
            int postCount = storage.save();
            System.out.println("Saved " + postCount + " posts.");
        } catch (IOException ex) {
            System.out.println("Save failed: " + ex.getMessage());
        }
    }

    /*
    ----------------
    Description:
    Creates the requested post using the rules of this post menu.

    Pre-condition:
    The required input values should be provided in a valid form.

    Post-condition:
    A new post is created when validation succeeds, and the created value or operation result is returned.
    ----------------
    */
    private void createPost() {
        String userId = readLine("User ID: ");
        String content = readLine("Content: ");
        System.out.println(postManager.createPost(userId, content).getMessage());
    }

    /*
    ----------------
    Description:
    Deletes the requested post through this post menu.

    Pre-condition:
    The target item should exist if a successful delete is expected.

    Post-condition:
    The target post is removed when it is found, and the operation result is returned.
    ----------------
    */
    private void deletePost() {
        String postId = readLine("Post ID: ");
        System.out.println(postManager.deletePost(postId).getMessage());
    }

    /*
    ----------------
    Description:
    Performs the like post operation for this post menu.

    Pre-condition:
    None.

    Post-condition:
    The operation is completed and any related object state is updated if the method logic requires it.
    ----------------
    */
    private void likePost() {
        String postId = readLine("Post ID: ");
        String userId = readLine("Liked by user ID: ");
        System.out.println(postManager.likePost(postId, userId).getMessage());
    }

    /*
    ----------------
    Description:
    Adds the requested comment to the data managed by this post menu.

    Pre-condition:
    Any required IDs or objects passed to the method should be valid.

    Post-condition:
    The requested comment is stored or linked when the operation succeeds, and the result of the operation is returned.
    ----------------
    */
    private void addComment() {
        String postId = readLine("Post ID: ");
        String userId = readLine("Commenter user ID: ");
        String content = readLine("Comment: ");
        System.out.println(commentManager.addComment(postId, userId, content).getMessage());
    }

    /*
    ----------------
    Description:
    Performs the search by hashtag operation for this post menu.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    private void searchByHashtag() {
        String hashtag = readLine("Hashtag: ");
        printPosts("Posts for " + HashtagIndex.normalizeHashtag(hashtag), postManager.searchByHashtag(hashtag));
    }

    /*
    ----------------
    Description:
    Displays information needed for the show trending hashtags step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void showTrendingHashtags() {
        List<TrendingAnalyzer.HashtagTrend> trends = trendingAnalyzer.getTrendingHashtags(10);
        if (trends.isEmpty()) {
            System.out.println("No hashtags found.");
            return;
        }
        for (TrendingAnalyzer.HashtagTrend trend : trends) {
            System.out.println(trend);
        }
    }

    /*
    ----------------
    Description:
    Displays information needed for the show most liked posts step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void showMostLikedPosts() {
        printPosts("Most liked posts", trendingAnalyzer.getMostLikedPosts(10));
    }

    /*
    ----------------
    Description:
    Displays information needed for the show all posts step.

    Pre-condition:
    Any data required for display should already be available.

    Post-condition:
    Formatted output is written to the console and no project data is changed unless noted elsewhere.
    ----------------
    */
    private void showAllPosts() {
        printPosts("All posts", storage.getAllPosts());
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
            System.out.println(post.getId() + " | user " + post.getUserId()
                    + " | likes " + post.getLikeCount() + " | " + post.getContent());
            for (Comment comment : post.getComments()) {
                System.out.println("  comment " + comment.getId() + " by " + comment.getUserId()
                        + ": " + comment.getContent());
            }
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
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("connecthub-posts-");
            PostStorage storage = new PostStorage(tempDir.resolve("posts.txt"), tempDir.resolve("hashtags.txt"));
            PostManager postManager = new PostManager(storage);
            TrendingAnalyzer trendingAnalyzer = new TrendingAnalyzer(storage);

            Post first = requirePost(postManager.createPost("u1", "Hello #Java #ADS"), "create first post");
            Post second = requirePost(postManager.createPost("u2", "Graphs and posts #ads #java"), "create second post");
            Post third = requirePost(postManager.createPost("u1", "No tags here"), "create third post");

            require(postManager.likePost(first.getId(), "u2").isSuccess(), "like first post");
            require(postManager.likePost(first.getId(), "u3").isSuccess(), "like first post again");
            require(postManager.likePost(first.getId(), "u2").getStatus() == PostManager.PostStatus.ALREADY_LIKED,
                    "reject duplicate like");
            require(postManager.likePost(second.getId(), "u1").isSuccess(), "like second post");
            require(postManager.addComment(first.getId(), "u2", "Nice post").isSuccess(), "add comment");

            require(postManager.searchByHashtag("#java").size() == 2, "search hashtag case-insensitively");
            require(trendingAnalyzer.getTrendingHashtags(1).get(0).getHashtag().equals("#ads"),
                    "sort trending hashtags by count then name");
            require(trendingAnalyzer.getMostLikedPosts(1).get(0).getId().equals(first.getId()),
                    "sort most liked posts");

            require(postManager.deletePost(third.getId()).isSuccess(), "delete post");
            require(storage.getPostById(third.getId()) == null, "deleted post removed from storage");

            int saved = storage.save();
            PostStorage loadedStorage = new PostStorage(tempDir.resolve("posts.txt"), tempDir.resolve("hashtags.txt"));
            int loaded = loadedStorage.load();
            require(saved == 2 && loaded == 2, "persistence post counts");
            require(loadedStorage.getPostById(first.getId()).getComments().size() == 1, "persist comments");
            require(loadedStorage.getPostById(first.getId()).getLikeCount() == 2, "persist likes");
            require(loadedStorage.getHashtagIndex().getPostIdsForHashtag("java").size() == 2, "persist hashtags");

            System.out.println("Posts and hashtags self-test passed.");
        } catch (IOException ex) {
            throw new IllegalStateException("Self-test failed: " + ex.getMessage(), ex);
        } finally {
            if (tempDir != null) {
                try {
                    Files.deleteIfExists(tempDir.resolve("posts.txt"));
                    Files.deleteIfExists(tempDir.resolve("hashtags.txt"));
                    Files.deleteIfExists(tempDir);
                } catch (IOException ignored) {
                    // Temp cleanup failure does not change post feature correctness.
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
    private static Post requirePost(PostManager.PostOperationResult result, String testName) {
        require(result.isSuccess() && result.getPost() != null, testName);
        return result.getPost();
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
