
package features.social_graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class SuggestionEngine {
    private static final int DEFAULT_MAX_DEPTH = 2;

    private final SocialGraph graph;

    public SuggestionEngine(SocialGraph graph) {
        this.graph = graph;
    }

    public List<String> suggestUsersToFollow(String userId) {
        return suggestUsersToFollow(userId, 10);
    }

    public List<String> suggestUsersToFollow(String userId, int limit) {
        return suggestUsersToFollow(userId, limit, DEFAULT_MAX_DEPTH);
    }

    public List<String> suggestUsersToFollow(String userId, int limit, int maxDepth) {
        String normalizedUserId = SocialGraph.normalizeUserId(userId);
        if (normalizedUserId == null || limit <= 0 || maxDepth < 2 || !graph.userExists(normalizedUserId)) {
            return Collections.emptyList();
        }

        Set<String> directFollowing = new HashSet<>(graph.getFollowing(normalizedUserId));
        Queue<String> queue = new ArrayDeque<>();
        Map<String, Integer> distance = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(normalizedUserId);
        distance.put(normalizedUserId, 0);
        visited.add(normalizedUserId);

        while (!queue.isEmpty()) {
            String currentUser = queue.remove();
            int currentDistance = distance.get(currentUser);

            if (currentDistance == maxDepth) {
                continue;
            }

            for (String nextUser : graph.getFollowingSet(currentUser)) {
                if (visited.add(nextUser)) {
                    distance.put(nextUser, currentDistance + 1);
                    queue.add(nextUser);
                }
            }
        }

        List<SuggestionCandidate> candidates = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : distance.entrySet()) {
            String candidateUserId = entry.getKey();
            int candidateDistance = entry.getValue();

            if (candidateDistance < 2
                    || candidateUserId.equals(normalizedUserId)
                    || directFollowing.contains(candidateUserId)) {
                continue;
            }

            candidates.add(new SuggestionCandidate(
                    candidateUserId,
                    candidateDistance,
                    countMutualFollowing(directFollowing, candidateUserId)));
        }

        Collections.sort(candidates);

        List<String> suggestions = new ArrayList<>();
        for (SuggestionCandidate candidate : candidates) {
            if (suggestions.size() == limit) {
                break;
            }
            suggestions.add(candidate.userId);
        }

        return suggestions;
    }

    private int countMutualFollowing(Set<String> directFollowing, String candidateUserId) {
        int mutualCount = 0;
        for (String followedUser : directFollowing) {
            if (graph.isFollowing(followedUser, candidateUserId)) {
                mutualCount++;
            }
        }
        return mutualCount;
    }

    private static final class SuggestionCandidate implements Comparable<SuggestionCandidate> {
        private final String userId;
        private final int distance;
        private final int mutualCount;

        private SuggestionCandidate(String userId, int distance, int mutualCount) {
            this.userId = userId;
            this.distance = distance;
            this.mutualCount = mutualCount;
        }

        @Override
        public int compareTo(SuggestionCandidate other) {
            if (distance != other.distance) {
                return Integer.compare(distance, other.distance);
            }

            if (mutualCount != other.mutualCount) {
                return Integer.compare(other.mutualCount, mutualCount);
            }

            return userId.compareTo(other.userId);
        }
    }
}
