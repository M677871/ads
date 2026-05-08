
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

/*
----------------
Class Description:
Represents the directed follow graph of the ConnectHub network.

Main Responsibility:
Its main responsibility is to store which user follows which other user using an adjacency-list structure.

Important Data Members:
Important data members include the adjacencyList map whose sets contain the follow targets for each user.

Project Role:
It fits into the overall project as the foundation for follow operations, suggestions, and shortest-path searches.
----------------
*/
public class SocialGraph {
    private final Map<String, Set<String>> adjacencyList;

    /*
    ----------------
    Description:
    Creates a new SocialGraph object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new SocialGraph instance is created with its internal fields initialized.
    ----------------
    */
    public SocialGraph() {
        this.adjacencyList = new HashMap<>();
    }

    /*
    ----------------
    Description:
    Adds the requested user to the data managed by this social graph.

    Pre-condition:
    Any required IDs or objects passed to the method should be valid.

    Post-condition:
    The requested user is stored or linked when the operation succeeds, and the result of the operation is returned.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Removes the requested user from the data managed by this social graph.

    Pre-condition:
    The item to remove should already be present if a removal result is expected.

    Post-condition:
    The matching user is removed when found, and the removed value or operation result is returned.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Performs the user exists operation for this social graph.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public boolean userExists(String userId) {
        String normalizedUserId = normalizeUserId(userId);
        return normalizedUserId != null && adjacencyList.containsKey(normalizedUserId);
    }

    /*
    ----------------
    Description:
    Performs the follow operation in the social graph.

    Pre-condition:
    The referenced user IDs should be provided and valid for the requested action.

    Post-condition:
    The follow relationship is updated when allowed, and the operation result is returned.
    ----------------
    */
    public boolean follow(String followerId, String followeeId) {
        String normalizedFollowerId = normalizeUserId(followerId);
        String normalizedFolloweeId = normalizeUserId(followeeId);

        if (!canCreateFollow(normalizedFollowerId, normalizedFolloweeId)) {
            return false;
        }

        return adjacencyList.get(normalizedFollowerId).add(normalizedFolloweeId);
    }

    /*
    ----------------
    Description:
    Performs the unfollow operation in the social graph.

    Pre-condition:
    The referenced user IDs should be provided and valid for the requested action.

    Post-condition:
    The follow relationship is updated when allowed, and the operation result is returned.
    ----------------
    */
    public boolean unfollow(String followerId, String followeeId) {
        String normalizedFollowerId = normalizeUserId(followerId);
        String normalizedFolloweeId = normalizeUserId(followeeId);

        if (normalizedFollowerId == null || normalizedFolloweeId == null) {
            return false;
        }

        Set<String> following = adjacencyList.get(normalizedFollowerId);
        return following != null && following.remove(normalizedFolloweeId);
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is following.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public boolean isFollowing(String followerId, String followeeId) {
        String normalizedFollowerId = normalizeUserId(followerId);
        String normalizedFolloweeId = normalizeUserId(followeeId);

        if (normalizedFollowerId == null || normalizedFolloweeId == null) {
            return false;
        }

        Set<String> following = adjacencyList.get(normalizedFollowerId);
        return following != null && following.contains(normalizedFolloweeId);
    }

    /*
    ----------------
    Description:
    Returns the following used by this social graph.

    Pre-condition:
    None.

    Post-condition:
    The requested following is returned and the object state is not changed.
    ----------------
    */
    public List<String> getFollowing(String userId) {
        String normalizedUserId = normalizeUserId(userId);
        if (normalizedUserId == null || !adjacencyList.containsKey(normalizedUserId)) {
            return Collections.emptyList();
        }

        return new ArrayList<>(adjacencyList.get(normalizedUserId));
    }

    /*
    ----------------
    Description:
    Returns the followers used by this social graph.

    Pre-condition:
    None.

    Post-condition:
    The requested followers is returned and the object state is not changed.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Returns the all users used by this social graph.

    Pre-condition:
    None.

    Post-condition:
    The requested all users is returned and the object state is not changed.
    ----------------
    */
    public List<String> getAllUsers() {
        List<String> users = new ArrayList<>(adjacencyList.keySet());
        Collections.sort(users);
        return users;
    }

    /*
    ----------------
    Description:
    Returns the user count used by this social graph.

    Pre-condition:
    None.

    Post-condition:
    The requested user count is returned and the object state is not changed.
    ----------------
    */
    public int getUserCount() {
        return adjacencyList.size();
    }

    /*
    ----------------
    Description:
    Returns the follow count used by this social graph.

    Pre-condition:
    None.

    Post-condition:
    The requested follow count is returned and the object state is not changed.
    ----------------
    */
    public int getFollowCount() {
        int count = 0;
        for (Set<String> following : adjacencyList.values()) {
            count += following.size();
        }
        return count;
    }

    /*
    ----------------
    Description:
    Clears the data currently stored in this social graph.

    Pre-condition:
    None.

    Post-condition:
    The relevant in-memory collections are emptied.
    ----------------
    */
    public void clear() {
        adjacencyList.clear();
    }

    /*
    ----------------
    Description:
    Returns the adjacency snapshot used by this social graph.

    Pre-condition:
    None.

    Post-condition:
    The requested adjacency snapshot is returned and the object state is not changed.
    ----------------
    */
    public Map<String, Set<String>> getAdjacencySnapshot() {
        Map<String, Set<String>> snapshot = new TreeMap<>();
        for (Map.Entry<String, Set<String>> entry : adjacencyList.entrySet()) {
            snapshot.put(entry.getKey(), new TreeSet<>(entry.getValue()));
        }
        return snapshot;
    }

    /*
    ----------------
    Description:
    Performs the can create follow operation for this social graph.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private boolean canCreateFollow(String followerId, String followeeId) {
        return followerId != null
                && followeeId != null
                && !Objects.equals(followerId, followeeId)
                && adjacencyList.containsKey(followerId)
                && adjacencyList.containsKey(followeeId);
    }

    /*
    ----------------
    Description:
    Normalizes a user ID value before it is stored or compared inside the social graph.

    Pre-condition:
    None.

    Post-condition:
    Returns a trimmed user ID, or null when the provided value is null or empty.
    ----------------
    */
    static String normalizeUserId(String userId) {
        if (userId == null) {
            return null;
        }

        String trimmed = userId.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /*
    ----------------
    Description:
    Returns the internal follow set for a user as a read-only collection.

    Pre-condition:
    The provided user ID should refer to a user whose outgoing follow relationships are being checked.

    Post-condition:
    Returns an unmodifiable set of followed user IDs, or an empty set when the user is missing or invalid.
    ----------------
    */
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
