
package features.posts_and_hashtags;

import core.models.Post;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
----------------
Class Description:
Represents the in-memory index that maps hashtags to post IDs.

Main Responsibility:
Its main responsibility is to extract hashtags from post content and keep lookup data up to date.

Important Data Members:
Important data members include the postsByHashtag map and the regular expression used to find hashtags.

Project Role:
It fits into the overall project by supporting hashtag search and trending analysis.
----------------
*/
public class HashtagIndex {
    private static final Pattern HASHTAG_PATTERN = Pattern.compile("(?<![A-Za-z0-9_])#([A-Za-z0-9_]+)");

    private final Map<String, List<String>> postsByHashtag;

    /*
    ----------------
    Description:
    Creates a new HashtagIndex object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new HashtagIndex instance is created with its internal fields initialized.
    ----------------
    */
    public HashtagIndex() {
        this.postsByHashtag = new HashMap<>();
    }

    /*
    ----------------
    Description:
    Extracts the values needed by this hashtag index from the provided content.

    Pre-condition:
    The input content should be available for scanning.

    Post-condition:
    Returns the extracted values without changing stored project data.
    ----------------
    */
    public List<String> extractHashtags(String content) {
        if (content == null || content.trim().isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> hashtags = new LinkedHashSet<>();
        Matcher matcher = HASHTAG_PATTERN.matcher(content);
        while (matcher.find()) {
            hashtags.add(normalizeHashtag(matcher.group(1)));
        }
        return new ArrayList<>(hashtags);
    }

    /*
    ----------------
    Description:
    Indexes the provided data inside this hashtag index.

    Pre-condition:
    The provided object should be valid for indexing.

    Post-condition:
    Internal lookup structures are updated so the indexed data can be found later.
    ----------------
    */
    public void indexPost(Post post) {
        if (post == null) {
            return;
        }

        for (String hashtag : extractHashtags(post.getContent())) {
            postsByHashtag.computeIfAbsent(hashtag, key -> new ArrayList<>());
            List<String> postIds = postsByHashtag.get(hashtag);
            if (!postIds.contains(post.getId())) {
                postIds.add(post.getId());
            }
        }
    }

    /*
    ----------------
    Description:
    Removes the requested post from the data managed by this hashtag index.

    Pre-condition:
    The item to remove should already be present if a removal result is expected.

    Post-condition:
    The matching post is removed when found, and the removed value or operation result is returned.
    ----------------
    */
    public void removePost(Post post) {
        if (post == null) {
            return;
        }

        for (String hashtag : extractHashtags(post.getContent())) {
            List<String> postIds = postsByHashtag.get(hashtag);
            if (postIds != null) {
                postIds.remove(post.getId());
                if (postIds.isEmpty()) {
                    postsByHashtag.remove(hashtag);
                }
            }
        }
    }

    /*
    ----------------
    Description:
    Returns the post ids for hashtag used by this hashtag index.

    Pre-condition:
    None.

    Post-condition:
    The requested post ids for hashtag is returned and the object state is not changed.
    ----------------
    */
    public List<String> getPostIdsForHashtag(String hashtag) {
        String normalized = normalizeHashtag(hashtag);
        if (normalized == null) {
            return Collections.emptyList();
        }

        List<String> postIds = postsByHashtag.get(normalized);
        if (postIds == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(postIds);
    }

    /*
    ----------------
    Description:
    Performs the snapshot operation for this hashtag index.

    Pre-condition:
    None.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public Map<String, List<String>> snapshot() {
        Map<String, List<String>> snapshot = new TreeMap<>();
        for (Map.Entry<String, List<String>> entry : postsByHashtag.entrySet()) {
            snapshot.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return snapshot;
    }

    /*
    ----------------
    Description:
    Clears the data currently stored in this hashtag index.

    Pre-condition:
    None.

    Post-condition:
    The relevant in-memory collections are emptied.
    ----------------
    */
    public void clear() {
        postsByHashtag.clear();
    }

    /*
    ----------------
    Description:
    Replaces the current data in this hashtag index with the provided data.

    Pre-condition:
    The provided replacement data should be in a usable form.

    Post-condition:
    Existing data is cleared and then repopulated from the supplied source.
    ----------------
    */
    public void replaceWith(Map<String, List<String>> hashtagMap) {
        clear();
        if (hashtagMap == null) {
            return;
        }
        for (Map.Entry<String, List<String>> entry : hashtagMap.entrySet()) {
            String hashtag = normalizeHashtag(entry.getKey());
            if (hashtag == null) {
                continue;
            }
            List<String> postIds = new ArrayList<>();
            for (String postId : entry.getValue()) {
                if (postId != null && !postId.trim().isEmpty() && !postIds.contains(postId.trim())) {
                    postIds.add(postId.trim());
                }
            }
            if (!postIds.isEmpty()) {
                postsByHashtag.put(hashtag, postIds);
            }
        }
    }

    /*
    ----------------
    Description:
    Normalizes the provided hashtag value into the format expected by the project.

    Pre-condition:
    None.

    Post-condition:
    Returns a cleaned version of the hashtag value, or null/empty output when the input is not usable.
    ----------------
    */
    public static String normalizeHashtag(String hashtag) {
        if (hashtag == null) {
            return null;
        }
        String trimmed = hashtag.trim();
        if (trimmed.startsWith("#")) {
            trimmed = trimmed.substring(1);
        }
        trimmed = trimmed.toLowerCase();
        return trimmed.isEmpty() ? null : "#" + trimmed;
    }
}
