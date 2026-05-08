package features.posts_and_hashtags;

import core.models.Post;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/*
----------------
Class Description:
Represents the analysis helper for trending hashtags and highly liked posts.

Main Responsibility:
Its main responsibility is to rank stored post data for summary views.

Important Data Members:
Important data members include the PostStorage reference used as the source of post and hashtag information.

Project Role:
It fits into the overall project by powering trend displays and popularity-based views.
----------------
*/
public class TrendingAnalyzer {

    /*
    ----------------
    Class Description:
    Represents one hashtag trend entry produced by the trending analyzer.

    Main Responsibility:
    Its main responsibility is to pair a hashtag with the number of posts that use it.

    Important Data Members:
    Important data members include the hashtag text and the post count.

    Project Role:
    It fits into the overall project as a simple value object used when displaying hashtag rankings.
    ----------------
    */
    public static final class HashtagTrend {

        private final String hashtag;
        private final int postCount;

        /*
        ----------------
        Description:
        Creates a new HashtagTrend object and initializes the data it needs to work.

        Pre-condition:
        None.

        Post-condition:
        A new HashtagTrend instance is created with its internal fields initialized.
        ----------------
        */
        public HashtagTrend(String hashtag, int postCount) {
            this.hashtag = hashtag;
            this.postCount = postCount;
        }

        /*
        ----------------
        Description:
        Returns the hashtag used by this hashtag trend.

        Pre-condition:
        None.

        Post-condition:
        The requested hashtag is returned and the object state is not changed.
        ----------------
        */
        public String getHashtag() {
            return hashtag;
        }

        /*
        ----------------
        Description:
        Returns the post count used by this hashtag trend.

        Pre-condition:
        None.

        Post-condition:
        The requested post count is returned and the object state is not changed.
        ----------------
        */
        public int getPostCount() {
            return postCount;
        }

        /*
        ----------------
        Description:
        Builds a text representation of this object for display or debugging.

        Pre-condition:
        None.

        Post-condition:
        Returns a string that summarizes the current object state.
        ----------------
        */
        @Override
        public String toString() {
            return hashtag + " (" + postCount + ")";
        }
    }

    private final PostStorage storage;

    /*
    ----------------
    Description:
    Creates a new TrendingAnalyzer object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new TrendingAnalyzer instance is created with its internal fields initialized.
    ----------------
    */
    public TrendingAnalyzer(PostStorage storage) {
        this.storage = storage;
    }

    /*
    ----------------
    Description:
    Calculates hashtag rankings based on how many posts use each hashtag.

    Pre-condition:
    The storage object should contain the current hashtag index.

    Post-condition:
    Returns a ranked list of hashtag trend objects without changing stored data.
    ----------------
    */
    public List<HashtagTrend> getTrendingHashtags(int limit) {
        List<HashtagTrend> trends = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : storage.getHashtagIndex().snapshot().entrySet()) {
            trends.add(new HashtagTrend(entry.getKey(), entry.getValue().size()));
        }
        trends.sort(Comparator.comparingInt(HashtagTrend::getPostCount).reversed()
                .thenComparing(HashtagTrend::getHashtag));
        return limit(trends, limit);
    }

    /*
    ----------------
    Description:
    Calculates the highest-ranked posts based on like count.

    Pre-condition:
    The storage object should contain the current posts.

    Post-condition:
    Returns a ranked list of posts without changing stored data.
    ----------------
    */
    public List<Post> getMostLikedPosts(int limit) {
        List<Post> posts = storage.getAllPosts();
        posts.sort(Comparator.comparingInt(Post::getLikeCount).reversed()
                .thenComparing(Post::getCreatedAt, Comparator.reverseOrder())
                .thenComparing(Post::getId));
        return limit(posts, limit);
    }

    /*
    ----------------
    Description:
    Performs the limit operation for this trending analyzer.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static <T> List<T> limit(List<T> values, int limit) {
        if (limit <= 0 || values.size() <= limit) {
            return values;
        }
        return new ArrayList<>(values.subList(0, limit));
    }
}
