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

/*
----------------
Class Description:
Represents the in-memory storage layer for posts and hashtag data.

Main Responsibility:
Its main responsibility is to keep posts indexed by ID and author while coordinating persistence files and hashtag updates.

Important Data Members:
Important data members include the post maps, the hashtag index, both file handlers, and the posts and hashtags file paths.

Project Role:
It fits into the overall project as the repository behind post, comment, hashtag, and feed features.
----------------
*/
public class PostStorage {
    private final Map<String, Post> postsById;
    private final Map<String, List<Post>> postsByUserId;
    private final HashtagIndex hashtagIndex;
    private final PostFileHandler postFileHandler;
    private final HashtagFileHandler hashtagFileHandler;
    private Path postsFilePath;
    private Path hashtagsFilePath;

    /*
    ----------------
    Description:
    Creates a new PostStorage object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new PostStorage instance is created with its internal fields initialized.
    ----------------
    */
    public PostStorage() {
        this(defaultPostsFilePath(), defaultHashtagsFilePath());
    }

    /*
    ----------------
    Description:
    Creates a new PostStorage object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new PostStorage instance is created with its internal fields initialized.
    ----------------
    */
    public PostStorage(Path postsFilePath, Path hashtagsFilePath) {
        this.postsById = new HashMap<>();
        this.postsByUserId = new HashMap<>();
        this.hashtagIndex = new HashtagIndex();
        this.postFileHandler = new PostFileHandler();
        this.hashtagFileHandler = new HashtagFileHandler();
        this.postsFilePath = postsFilePath;
        this.hashtagsFilePath = hashtagsFilePath;
    }

    /*
    ----------------
    Description:
    Adds the requested post to the data managed by this post storage.

    Pre-condition:
    Any required IDs or objects passed to the method should be valid.

    Post-condition:
    The requested post is stored or linked when the operation succeeds, and the result of the operation is returned.
    ----------------
    */
    public boolean addPost(Post post) {
        if (post == null || postsById.containsKey(post.getId())) {
            return false;
        }
        postsById.put(post.getId(), post);
        postsByUserId.computeIfAbsent(post.getUserId(), key -> new ArrayList<>()).add(post);
        hashtagIndex.indexPost(post);
        return true;
    }

    /*
    ----------------
    Description:
    Removes the requested post from the data managed by this post storage.

    Pre-condition:
    The item to remove should already be present if a removal result is expected.

    Post-condition:
    The matching post is removed when found, and the removed value or operation result is returned.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Returns the post by id used by this post storage.

    Pre-condition:
    None.

    Post-condition:
    The requested post by id is returned and the object state is not changed.
    ----------------
    */
    public Post getPostById(String postId) {
        return postsById.get(normalizeText(postId));
    }

    /*
    ----------------
    Description:
    Returns the posts by user id used by this post storage.

    Pre-condition:
    None.

    Post-condition:
    The requested posts by user id is returned and the object state is not changed.
    ----------------
    */
    public List<Post> getPostsByUserId(String userId) {
        List<Post> posts = postsByUserId.get(normalizeText(userId));
        if (posts == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(posts);
    }

    /*
    ----------------
    Description:
    Returns the all posts used by this post storage.

    Pre-condition:
    None.

    Post-condition:
    The requested all posts is returned and the object state is not changed.
    ----------------
    */
    public List<Post> getAllPosts() {
        return new ArrayList<>(postsById.values());
    }

    /*
    ----------------
    Description:
    Returns the posts by ids used by this post storage.

    Pre-condition:
    None.

    Post-condition:
    The requested posts by ids is returned and the object state is not changed.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Returns the hashtag index used by this post storage.

    Pre-condition:
    None.

    Post-condition:
    The requested hashtag index is returned and the object state is not changed.
    ----------------
    */
    public HashtagIndex getHashtagIndex() {
        return hashtagIndex;
    }

    /*
    ----------------
    Description:
    Returns the posts by id snapshot used by this post storage.

    Pre-condition:
    None.

    Post-condition:
    The requested posts by id snapshot is returned and the object state is not changed.
    ----------------
    */
    public Map<String, Post> getPostsByIdSnapshot() {
        return new TreeMap<>(postsById);
    }

    /*
    ----------------
    Description:
    Returns the posts by user id snapshot used by this post storage.

    Pre-condition:
    None.

    Post-condition:
    The requested posts by user id snapshot is returned and the object state is not changed.
    ----------------
    */
    public Map<String, List<Post>> getPostsByUserIdSnapshot() {
        Map<String, List<Post>> snapshot = new TreeMap<>();
        for (Map.Entry<String, List<Post>> entry : postsByUserId.entrySet()) {
            snapshot.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return snapshot;
    }

    /*
    ----------------
    Description:
    Performs the size operation for this post storage.

    Pre-condition:
    None.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public int size() {
        return postsById.size();
    }

    /*
    ----------------
    Description:
    Clears the data currently stored in this post storage.

    Pre-condition:
    None.

    Post-condition:
    The relevant in-memory collections are emptied.
    ----------------
    */
    public void clear() {
        postsById.clear();
        postsByUserId.clear();
        hashtagIndex.clear();
    }

    /*
    ----------------
    Description:
    Loads data needed by this post storage from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Saves the current data managed by this post storage to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
    public int save() throws IOException {
        List<Post> posts = getAllPosts();
        postFileHandler.saveToFile(postsFilePath, posts);
        hashtagFileHandler.saveToFile(hashtagsFilePath, hashtagIndex.snapshot());
        return posts.size();
    }

    /*
    ----------------
    Description:
    Returns the posts file path used by this post storage.

    Pre-condition:
    None.

    Post-condition:
    The requested posts file path is returned and the object state is not changed.
    ----------------
    */
    public Path getPostsFilePath() {
        return postsFilePath;
    }

    /*
    ----------------
    Description:
    Updates the posts file path stored in this post storage.

    Pre-condition:
    The provided value should be valid for the field being updated.

    Post-condition:
    The stored posts file path is updated to match the provided value.
    ----------------
    */
    public void setPostsFilePath(Path postsFilePath) {
        this.postsFilePath = postsFilePath;
    }

    /*
    ----------------
    Description:
    Returns the hashtags file path used by this post storage.

    Pre-condition:
    None.

    Post-condition:
    The requested hashtags file path is returned and the object state is not changed.
    ----------------
    */
    public Path getHashtagsFilePath() {
        return hashtagsFilePath;
    }

    /*
    ----------------
    Description:
    Updates the hashtags file path stored in this post storage.

    Pre-condition:
    The provided value should be valid for the field being updated.

    Post-condition:
    The stored hashtags file path is updated to match the provided value.
    ----------------
    */
    public void setHashtagsFilePath(Path hashtagsFilePath) {
        this.hashtagsFilePath = hashtagsFilePath;
    }

    /*
    ----------------
    Description:
    Rebuilds internal derived data for this post storage.

    Pre-condition:
    The base data needed for rebuilding should already be loaded.

    Post-condition:
    Derived lookup structures are recalculated from the current stored data.
    ----------------
    */
    public void rebuildHashtagIndex() {
        hashtagIndex.clear();
        for (Post post : postsById.values()) {
            hashtagIndex.indexPost(post);
        }
    }

    /*
    ----------------
    Description:
    Performs the only existing post ids operation for this post storage.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Normalizes the provided text value into the format expected by the project.

    Pre-condition:
    None.

    Post-condition:
    Returns a cleaned version of the text value, or null/empty output when the input is not usable.
    ----------------
    */
    private static String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /*
    ----------------
    Description:
    Performs the default posts file path operation for this post storage.

    Pre-condition:
    None.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public static Path defaultPostsFilePath() {
        Path projectLocalPath = Paths.get("data", "posts.txt");
        if (java.nio.file.Files.exists(projectLocalPath)) {
            return projectLocalPath;
        }
        return Paths.get("ConnectHub", "data", "posts.txt");
    }

    /*
    ----------------
    Description:
    Performs the default hashtags file path operation for this post storage.

    Pre-condition:
    None.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public static Path defaultHashtagsFilePath() {
        Path projectLocalPath = Paths.get("data", "hashtags.txt");
        if (java.nio.file.Files.exists(projectLocalPath)) {
            return projectLocalPath;
        }
        return Paths.get("ConnectHub", "data", "hashtags.txt");
    }
}
