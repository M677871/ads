
package features.feed;

import core.models.Post;
import core.utils.SortHelper;

import java.util.Comparator;
import java.util.List;

/*
----------------
Class Description:
Represents the helper that orders feed posts for display.

Main Responsibility:
Its main responsibility is to sort posts by recency or popularity and apply result limits.

Important Data Members:
This class stores no long-term state because it only performs sorting work on provided lists.

Project Role:
It fits into the overall project by giving the feed feature reusable ordering rules.
----------------
*/
public class FeedSorter {
    /*
    ----------------
    Description:
    Sorts data according to the by newest rule used by this class.

    Pre-condition:
    The provided collection should be available for sorting.

    Post-condition:
    Returns sorted results without changing the intended meaning of the stored data.
    ----------------
    */
    public List<Post> sortByNewest(List<Post> posts, int limit) {
        List<Post> sortedPosts = SortHelper.sortedCopy(posts,
                Comparator.comparing(Post::getCreatedAt, Comparator.reverseOrder())
                        .thenComparing(Post::getId));
        return SortHelper.limit(sortedPosts, limit);
    }

    /*
    ----------------
    Description:
    Sorts data according to the by most liked rule used by this class.

    Pre-condition:
    The provided collection should be available for sorting.

    Post-condition:
    Returns sorted results without changing the intended meaning of the stored data.
    ----------------
    */
    public List<Post> sortByMostLiked(List<Post> posts, int limit) {
        List<Post> sortedPosts = SortHelper.sortedCopy(posts,
                Comparator.comparingInt(Post::getLikeCount).reversed()
                        .thenComparing(Post::getCreatedAt, Comparator.reverseOrder())
                        .thenComparing(Post::getId));
        return SortHelper.limit(sortedPosts, limit);
    }
}
