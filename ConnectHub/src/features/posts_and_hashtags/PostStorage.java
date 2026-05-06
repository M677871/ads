package features.posts_and_hashtags;

import core.models.Post;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class PostStorage {
    private final Map<String, Post> postsById;
    private final Map<String, List<Post>> postsByUserId;
    private final HashtagIndex hashtagIndex;
    private final PostFileHandler postFileHandler;
    private final HashtagFileHandler hashtagFileHandler;
    private Path postsFilePath;
    private Path hashtagsFilePath;

    public PostStorage() {
        this(defaultPostsFilePath(), defaultHashtagsFilePath());
    }

    public PostStorage(Path postsFilePath, Path hashtagsFilePath) {
        this.postsById = new HashMap<>();
        this.postsByUserId = new HashMap<>();
        this.hashtagIndex = new HashtagIndex();
        this.postFileHandler = new PostFileHandler();
        this.hashtagFileHandler = new HashtagFileHandler();
        this.postsFilePath = postsFilePath;
        this.hashtagsFilePath = hashtagsFilePath;
    }

    public boolean addPost(Post post) {
        if (post == null || postsById.containsKey(post.getId())) {
            return false;
        }
        postsById.put(post.getId(), post);
        postsByUserId.computeIfAbsent(post.getUserId(), key -> new ArrayList<>()).add(post);
        hashtagIndex.indexPost(post);
        return true;
    }

    public Post removePost(String postId) {
        Post removedPost = postsById.remove(normalizeText(postId));
        if (removedPost == null) {
            return null;
        }

        List<Post> userPosts = postsByUserId.get(removedPost.getUserId());
        if (userPosts != null) {
            userPosts.remove(removedPost);
            if (userPosts.isEmpty()) {
                postsByUserId.remove(removedPost.getUserId());
            }
        }
        hashtagIndex.removePost(removedPost);
        return removedPost;
    }

    public Post getPostById(String postId) {
        return postsById.get(normalizeText(postId));
    }

    public List<Post> getPostsByUserId(String userId) {
        List<Post> posts = postsByUserId.get(normalizeText(userId));
        if (posts == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(posts);
    }

    public List<Post> getAllPosts() {
        return new ArrayList<>(postsById.values());
    }

    public List<Post> getPostsByIds(List<String> postIds) {
        if (postIds == null) {
            return Collections.emptyList();
        }
        List<Post> posts = new ArrayList<>();
        for (String postId : postIds) {
            Post post = getPostById(postId);
            if (post != null) {
                posts.add(post);
            }
        }
        return posts;
    }

    public HashtagIndex getHashtagIndex() {
        return hashtagIndex;
    }

    public Map<String, Post> getPostsByIdSnapshot() {
        return new TreeMap<>(postsById);
    }

    public Map<String, List<Post>> getPostsByUserIdSnapshot() {
        Map<String, List<Post>> snapshot = new TreeMap<>();
        for (Map.Entry<String, List<Post>> entry : postsByUserId.entrySet()) {
            snapshot.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return snapshot;
    }

    public int size() {
        return postsById.size();
    }

    public void clear() {
        postsById.clear();
        postsByUserId.clear();
        hashtagIndex.clear();
    }

    public int load() throws IOException {
        clear();
        List<Post> loadedPosts = postFileHandler.loadFromFile(postsFilePath);
        for (Post post : loadedPosts) {
            addPost(post);
        }
        if (java.nio.file.Files.exists(hashtagsFilePath)) {
            Map<String, List<String>> loadedIndex = hashtagFileHandler.loadFromFile(hashtagsFilePath);
            hashtagIndex.replaceWith(onlyExistingPostIds(loadedIndex));
        }
        return loadedPosts.size();
    }

    public int save() throws IOException {
        List<Post> posts = getAllPosts();
        postFileHandler.saveToFile(postsFilePath, posts);
        hashtagFileHandler.saveToFile(hashtagsFilePath, hashtagIndex.snapshot());
        return posts.size();
    }

    public Path getPostsFilePath() {
        return postsFilePath;
    }

    public void setPostsFilePath(Path postsFilePath) {
        this.postsFilePath = postsFilePath;
    }

    public Path getHashtagsFilePath() {
        return hashtagsFilePath;
    }

    public void setHashtagsFilePath(Path hashtagsFilePath) {
        this.hashtagsFilePath = hashtagsFilePath;
    }

    public void rebuildHashtagIndex() {
        hashtagIndex.clear();
        for (Post post : postsById.values()) {
            hashtagIndex.indexPost(post);
        }
    }

    private Map<String, List<String>> onlyExistingPostIds(Map<String, List<String>> source) {
        Map<String, List<String>> cleaned = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : source.entrySet()) {
            Set<String> existingIds = new LinkedHashSet<>();
            for (String postId : entry.getValue()) {
                if (postsById.containsKey(postId)) {
                    existingIds.add(postId);
                }
            }
            if (!existingIds.isEmpty()) {
                cleaned.put(entry.getKey(), new ArrayList<>(existingIds));
            }
        }
        return cleaned;
    }

    private static String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static Path defaultPostsFilePath() {
        Path projectLocalPath = Paths.get("data", "posts.txt");
        if (java.nio.file.Files.exists(projectLocalPath)) {
            return projectLocalPath;
        }
        return Paths.get("ConnectHub", "data", "posts.txt");
    }

    public static Path defaultHashtagsFilePath() {
        Path projectLocalPath = Paths.get("data", "hashtags.txt");
        if (java.nio.file.Files.exists(projectLocalPath)) {
            return projectLocalPath;
        }
        return Paths.get("ConnectHub", "data", "hashtags.txt");
    }
}
