
package features.feed;

import core.models.Post;
import features.posts_and_hashtags.PostStorage;
import features.social_graph.SocialGraph;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class FeedGenerator {
    private final PostStorage postStorage;
    private final SocialGraph socialGraph;
    private final FeedSorter feedSorter;

    public FeedGenerator(PostStorage postStorage, SocialGraph socialGraph) {
        this(postStorage, socialGraph, new FeedSorter());
    }

    public FeedGenerator(PostStorage postStorage, SocialGraph socialGraph, FeedSorter feedSorter) {
        this.postStorage = postStorage;
        this.socialGraph = socialGraph;
        this.feedSorter = feedSorter;
    }

    public List<Post> generateNewestFeed(String userId, int limit) {
        return feedSorter.sortByNewest(collectVisiblePosts(userId), limit);
    }

    public List<Post> generateMostLikedFeed(String userId, int limit) {
        return feedSorter.sortByMostLiked(collectVisiblePosts(userId), limit);
    }

    private List<Post> collectVisiblePosts(String userId) {
        String normalizedUserId = normalizeText(userId);
        if (normalizedUserId == null) {
            return new ArrayList<>();
        }

        Set<String> visibleUserIds = new LinkedHashSet<>();
        visibleUserIds.add(normalizedUserId);
        visibleUserIds.addAll(socialGraph.getFollowing(normalizedUserId));

        List<Post> posts = new ArrayList<>();
        for (String visibleUserId : visibleUserIds) {
            posts.addAll(postStorage.getPostsByUserId(visibleUserId));
        }
        return posts;
    }

    private static String normalizeText(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
