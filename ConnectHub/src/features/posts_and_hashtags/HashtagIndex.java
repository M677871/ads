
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

public class HashtagIndex {
    private static final Pattern HASHTAG_PATTERN = Pattern.compile("(?<![A-Za-z0-9_])#([A-Za-z0-9_]+)");

    private final Map<String, List<String>> postsByHashtag;

    public HashtagIndex() {
        this.postsByHashtag = new HashMap<>();
    }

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

    public Map<String, List<String>> snapshot() {
        Map<String, List<String>> snapshot = new TreeMap<>();
        for (Map.Entry<String, List<String>> entry : postsByHashtag.entrySet()) {
            snapshot.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return snapshot;
    }

    public void clear() {
        postsByHashtag.clear();
    }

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
