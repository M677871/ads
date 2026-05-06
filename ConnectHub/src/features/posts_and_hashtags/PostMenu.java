
package features.posts_and_hashtags;

import core.models.Comment;
import core.models.Post;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class PostMenu {
    private final PostStorage storage;
    private final PostManager postManager;
    private final CommentManager commentManager;
    private final TrendingAnalyzer trendingAnalyzer;
    private final Scanner scanner;

    public PostMenu() {
        this(new PostStorage(), new Scanner(System.in));
    }

    public PostMenu(PostStorage storage, Scanner scanner) {
        this.storage = storage;
        this.postManager = new PostManager(storage);
        this.commentManager = new CommentManager(postManager, storage);
        this.trendingAnalyzer = new TrendingAnalyzer(storage);
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTest();
            return;
        }

        PostMenu postMenu = new PostMenu();
        postMenu.autoLoad();
        postMenu.start();
    }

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

    private void loadPosts() {
        try {
            int postCount = storage.load();
            System.out.println("Loaded " + postCount + " posts.");
        } catch (IOException ex) {
            System.out.println("Load failed: " + ex.getMessage());
        }
    }

    private void savePosts() {
        try {
            int postCount = storage.save();
            System.out.println("Saved " + postCount + " posts.");
        } catch (IOException ex) {
            System.out.println("Save failed: " + ex.getMessage());
        }
    }

    private void createPost() {
        String userId = readLine("User ID: ");
        String content = readLine("Content: ");
        System.out.println(postManager.createPost(userId, content).getMessage());
    }

    private void deletePost() {
        String postId = readLine("Post ID: ");
        System.out.println(postManager.deletePost(postId).getMessage());
    }

    private void likePost() {
        String postId = readLine("Post ID: ");
        String userId = readLine("Liked by user ID: ");
        System.out.println(postManager.likePost(postId, userId).getMessage());
    }

    private void addComment() {
        String postId = readLine("Post ID: ");
        String userId = readLine("Commenter user ID: ");
        String content = readLine("Comment: ");
        System.out.println(commentManager.addComment(postId, userId, content).getMessage());
    }

    private void searchByHashtag() {
        String hashtag = readLine("Hashtag: ");
        printPosts("Posts for " + HashtagIndex.normalizeHashtag(hashtag), postManager.searchByHashtag(hashtag));
    }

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

    private void showMostLikedPosts() {
        printPosts("Most liked posts", trendingAnalyzer.getMostLikedPosts(10));
    }

    private void showAllPosts() {
        printPosts("All posts", storage.getAllPosts());
    }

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

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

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

    private static Post requirePost(PostManager.PostOperationResult result, String testName) {
        require(result.isSuccess() && result.getPost() != null, testName);
        return result.getPost();
    }

    private static void require(boolean condition, String testName) {
        if (!condition) {
            throw new IllegalStateException("Self-test failed: " + testName);
        }
    }
}
