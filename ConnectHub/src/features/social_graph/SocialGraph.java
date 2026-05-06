
package features.social_graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Directed social graph implemented with an adjacency list.
 *
 * Edge meaning:
 * followerId -> followeeId means "followerId follows followeeId".
 */
public class SocialGraph {
    private final Map<String, Set<String>> adjacencyList;

    public SocialGraph() {
        this.adjacencyList = new HashMap<>();
    }

    public boolean addUser(String userId) {
        String normalizedUserId = normalizeUserId(userId);
        if (normalizedUserId == null) {
            return false;
        }

        if (adjacencyList.containsKey(normalizedUserId)) {
            return false;
        }

        adjacencyList.put(normalizedUserId, new TreeSet<>());
        return true;
    }

    public boolean removeUser(String userId) {
        String normalizedUserId = normalizeUserId(userId);
        if (normalizedUserId == null || !adjacencyList.containsKey(normalizedUserId)) {
            return false;
        }

        adjacencyList.remove(normalizedUserId);
        for (Set<String> following : adjacencyList.values()) {
            following.remove(normalizedUserId);
        }
        return true;
    }

    public boolean userExists(String userId) {
        String normalizedUserId = normalizeUserId(userId);
        return normalizedUserId != null && adjacencyList.containsKey(normalizedUserId);
    }

    public boolean follow(String followerId, String followeeId) {
        String normalizedFollowerId = normalizeUserId(followerId);
        String normalizedFolloweeId = normalizeUserId(followeeId);

        if (!canCreateFollow(normalizedFollowerId, normalizedFolloweeId)) {
            return false;
        }

        return adjacencyList.get(normalizedFollowerId).add(normalizedFolloweeId);
    }

    public boolean unfollow(String followerId, String followeeId) {
        String normalizedFollowerId = normalizeUserId(followerId);
        String normalizedFolloweeId = normalizeUserId(followeeId);

        if (normalizedFollowerId == null || normalizedFolloweeId == null) {
            return false;
        }

        Set<String> following = adjacencyList.get(normalizedFollowerId);
        return following != null && following.remove(normalizedFolloweeId);
    }

    public boolean isFollowing(String followerId, String followeeId) {
        String normalizedFollowerId = normalizeUserId(followerId);
        String normalizedFolloweeId = normalizeUserId(followeeId);

        if (normalizedFollowerId == null || normalizedFolloweeId == null) {
            return false;
        }

        Set<String> following = adjacencyList.get(normalizedFollowerId);
        return following != null && following.contains(normalizedFolloweeId);
    }

    public List<String> getFollowing(String userId) {
        String normalizedUserId = normalizeUserId(userId);
        if (normalizedUserId == null || !adjacencyList.containsKey(normalizedUserId)) {
            return Collections.emptyList();
        }

        return new ArrayList<>(adjacencyList.get(normalizedUserId));
    }

    public List<String> getFollowers(String userId) {
        String normalizedUserId = normalizeUserId(userId);
        if (normalizedUserId == null || !adjacencyList.containsKey(normalizedUserId)) {
            return Collections.emptyList();
        }

        List<String> followers = new ArrayList<>();
        for (Map.Entry<String, Set<String>> entry : adjacencyList.entrySet()) {
            if (entry.getValue().contains(normalizedUserId)) {
                followers.add(entry.getKey());
            }
        }
        Collections.sort(followers);
        return followers;
    }

    public List<String> getAllUsers() {
        List<String> users = new ArrayList<>(adjacencyList.keySet());
        Collections.sort(users);
        return users;
    }

    public int getUserCount() {
        return adjacencyList.size();
    }

    public int getFollowCount() {
        int count = 0;
        for (Set<String> following : adjacencyList.values()) {
            count += following.size();
        }
        return count;
    }

    public void clear() {
        adjacencyList.clear();
    }

    public Map<String, Set<String>> getAdjacencySnapshot() {
        Map<String, Set<String>> snapshot = new TreeMap<>();
        for (Map.Entry<String, Set<String>> entry : adjacencyList.entrySet()) {
            snapshot.put(entry.getKey(), new TreeSet<>(entry.getValue()));
        }
        return snapshot;
    }

    private boolean canCreateFollow(String followerId, String followeeId) {
        return followerId != null
                && followeeId != null
                && !Objects.equals(followerId, followeeId)
                && adjacencyList.containsKey(followerId)
                && adjacencyList.containsKey(followeeId);
    }

    static String normalizeUserId(String userId) {
        if (userId == null) {
            return null;
        }

        String trimmed = userId.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    Set<String> getFollowingSet(String userId) {
        String normalizedUserId = normalizeUserId(userId);
        if (normalizedUserId == null) {
            return Collections.emptySet();
        }

        Set<String> following = adjacencyList.get(normalizedUserId);
        if (following == null) {
            return Collections.emptySet();
        }

        return Collections.unmodifiableSet(following);
    }
}
