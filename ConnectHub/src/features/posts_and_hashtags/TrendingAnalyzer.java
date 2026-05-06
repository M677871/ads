
package features.posts_and_hashtags;

import core.models.Post;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class TrendingAnalyzer {
    public static final class HashtagTrend {
        private final String hashtag;
        private final int postCount;

        public HashtagTrend(String hashtag, int postCount) {
            this.hashtag = hashtag;
            this.postCount = postCount;
        }

        public String getHashtag() {
            return hashtag;
        }

        public int getPostCount() {
            return postCount;
        }

        @Override
        public String toString() {
            return hashtag + " (" + postCount + ")";
        }
    }

    private final PostStorage storage;

    public TrendingAnalyzer(PostStorage storage) {
        this.storage = storage;
    }

    public List<HashtagTrend> getTrendingHashtags(int limit) {
        List<HashtagTrend> trends = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : storage.getHashtagIndex().snapshot().entrySet()) {
            trends.add(new HashtagTrend(entry.getKey(), entry.getValue().size()));
        }
        trends.sort(Comparator.comparingInt(HashtagTrend::getPostCount).reversed()
                .thenComparing(HashtagTrend::getHashtag));
        return limit(trends, limit);
    }

    public List<Post> getMostLikedPosts(int limit) {
        List<Post> posts = storage.getAllPosts();
        posts.sort(Comparator.comparingInt(Post::getLikeCount).reversed()
                .thenComparing(Post::getCreatedAt, Comparator.reverseOrder())
                .thenComparing(Post::getId));
        return limit(posts, limit);
    }

    private static <T> List<T> limit(List<T> values, int limit) {
        if (limit <= 0 || values.size() <= limit) {
            return values;
        }
        return new ArrayList<>(values.subList(0, limit));
    }
}
