
package features.feed;

import core.models.Post;
import features.posts_and_hashtags.PostStorage;
import features.social_graph.SocialGraph;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/*
----------------
Class Description:
Represents the component that builds a visible feed for a user.

Main Responsibility:
Its main responsibility is to collect posts from the current user and followed users before sorting them.

Important Data Members:
Important data members include the post storage, social graph, and feed sorter used to prepare the final feed.

Project Role:
It fits into the overall project as the feature that converts graph relationships and posts into timeline results.
----------------
*/
public class FeedGenerator {
    private final PostStorage postStorage;
    private final SocialGraph socialGraph;
    private final FeedSorter feedSorter;

    /*
    ----------------
    Description:
    Creates a new FeedGenerator object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new FeedGenerator instance is created with its internal fields initialized.
    ----------------
    */
    public FeedGenerator(PostStorage postStorage, SocialGraph socialGraph) {
        this(postStorage, socialGraph, new FeedSorter());
    }

    /*
    ----------------
    Description:
    Creates a new FeedGenerator object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new FeedGenerator instance is created with its internal fields initialized.
    ----------------
    */
    public FeedGenerator(PostStorage postStorage, SocialGraph socialGraph, FeedSorter feedSorter) {
        this.postStorage = postStorage;
        this.socialGraph = socialGraph;
        this.feedSorter = feedSorter;
    }

    /*
    ----------------
    Description:
    Builds a visible feed for the user and sorts it from newest to oldest.

    Pre-condition:
    The user ID should identify a user whose feed is being requested.

    Post-condition:
    Returns a list of visible posts ordered by creation time.
    ----------------
    */
    public List<Post> generateNewestFeed(String userId, int limit) {
        return feedSorter.sortByNewest(collectVisiblePosts(userId), limit);
    }

    /*
    ----------------
    Description:
    Builds a visible feed for the user and sorts it by like count.

    Pre-condition:
    The user ID should identify a user whose feed is being requested.

    Post-condition:
    Returns a list of visible posts ordered by popularity and recency.
    ----------------
    */
    public List<Post> generateMostLikedFeed(String userId, int limit) {
        return feedSorter.sortByMostLiked(collectVisiblePosts(userId), limit);
    }

    /*
    ----------------
    Description:
    Performs the collect visible posts operation for this feed generator.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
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
}
