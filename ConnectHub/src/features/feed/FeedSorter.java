
package features.feed;

import core.models.Post;
import core.utils.SortHelper;

import java.util.Comparator;
import java.util.List;

public class FeedSorter {
    public List<Post> sortByNewest(List<Post> posts, int limit) {
        List<Post> sortedPosts = SortHelper.sortedCopy(posts,
                Comparator.comparing(Post::getCreatedAt, Comparator.reverseOrder())
                        .thenComparing(Post::getId));
        return SortHelper.limit(sortedPosts, limit);
    }

    public List<Post> sortByMostLiked(List<Post> posts, int limit) {
        List<Post> sortedPosts = SortHelper.sortedCopy(posts,
                Comparator.comparingInt(Post::getLikeCount).reversed()
                        .thenComparing(Post::getCreatedAt, Comparator.reverseOrder())
                        .thenComparing(Post::getId));
        return SortHelper.limit(sortedPosts, limit);
    }
}
