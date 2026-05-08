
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

/*
----------------
Class Description:
Represents the helper that recommends users to follow.

Main Responsibility:
Its main responsibility is to search the social graph and rank reachable users who are not already followed.

Important Data Members:
Important data members include the SocialGraph reference and the default maximum search depth constant.

Project Role:
It fits into the overall project by providing friend-suggestion behavior based on graph structure.
----------------
*/
public class SuggestionEngine {
    private static final int DEFAULT_MAX_DEPTH = 2;

    private final SocialGraph graph;

    /*
    ----------------
    Description:
    Creates a new SuggestionEngine object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new SuggestionEngine instance is created with its internal fields initialized.
    ----------------
    */
    public SuggestionEngine(SocialGraph graph) {
        this.graph = graph;
    }

    /*
    ----------------
    Description:
    Builds a ranked list of users that the given user may want to follow.

    Pre-condition:
    The user ID should exist in the graph, and the limit and depth values should be valid when provided.

    Post-condition:
    Returns suggested user IDs without changing the graph.
    ----------------
    */
    public List<String> suggestUsersToFollow(String userId) {
        return suggestUsersToFollow(userId, 10);
    }

    /*
    ----------------
    Description:
    Builds a ranked list of users that the given user may want to follow.

    Pre-condition:
    The user ID should exist in the graph, and the limit and depth values should be valid when provided.

    Post-condition:
    Returns suggested user IDs without changing the graph.
    ----------------
    */
    public List<String> suggestUsersToFollow(String userId, int limit) {
        return suggestUsersToFollow(userId, limit, DEFAULT_MAX_DEPTH);
    }

    /*
    ----------------
    Description:
    Builds a ranked list of users that the given user may want to follow.

    Pre-condition:
    The user ID should exist in the graph, and the limit and depth values should be valid when provided.

    Post-condition:
    Returns suggested user IDs without changing the graph.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Performs the count mutual following operation for this suggestion engine.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private int countMutualFollowing(Set<String> directFollowing, String candidateUserId) {
        int mutualCount = 0;
        for (String followedUser : directFollowing) {
            if (graph.isFollowing(followedUser, candidateUserId)) {
                mutualCount++;
            }
        }
        return mutualCount;
    }

    /*
    ----------------
    Class Description:
    Represents an internal candidate user considered by the suggestion engine.

    Main Responsibility:
    Its main responsibility is to store the candidate ID together with ranking information such as distance and mutual links.

    Important Data Members:
    Important data members include the userId, distance, and mutualCount fields.

    Project Role:
    It fits into the overall project as a private helper used to sort follow suggestions.
    ----------------
    */
    private static final class SuggestionCandidate implements Comparable<SuggestionCandidate> {
        private final String userId;
        private final int distance;
        private final int mutualCount;

        /*
        ----------------
        Description:
        Creates a new SuggestionCandidate object and initializes the data it needs to work.

        Pre-condition:
        None.

        Post-condition:
        A new SuggestionCandidate instance is created with its internal fields initialized.
        ----------------
        */
        private SuggestionCandidate(String userId, int distance, int mutualCount) {
            this.userId = userId;
            this.distance = distance;
            this.mutualCount = mutualCount;
        }

        /*
        ----------------
        Description:
        Compares this object with another object to determine ordering.

        Pre-condition:
        The other object should be a valid value of the same comparable type.

        Post-condition:
        Returns a negative, zero, or positive value that describes the ordering result.
        ----------------
        */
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
