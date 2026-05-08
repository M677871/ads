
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
Represents the helper that searches for shortest user-to-user connections in the social graph.

Main Responsibility:
Its main responsibility is to run breadth-first search and rebuild the discovered path.

Important Data Members:
Important data members include the SocialGraph reference used as the search space.

Project Role:
It fits into the overall project by supporting shortest connection queries in the demo and menu views.
----------------
*/
public class PathFinder {
    private final SocialGraph graph;

    /*
    ----------------
    Description:
    Creates a new PathFinder object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new PathFinder instance is created with its internal fields initialized.
    ----------------
    */
    public PathFinder(SocialGraph graph) {
        this.graph = graph;
    }

    /*
    ----------------
    Description:
    Finds the shortest directed connection path between two users using breadth-first search.

    Pre-condition:
    Both user IDs should refer to users that exist in the graph.

    Post-condition:
    Returns the shortest path as a list of user IDs, or an empty list if no path exists.
    ----------------
    */
    public List<String> findShortestConnection(String startUserId, String targetUserId) {
        String start = SocialGraph.normalizeUserId(startUserId);
        String target = SocialGraph.normalizeUserId(targetUserId);

        if (start == null || target == null || !graph.userExists(start) || !graph.userExists(target)) {
            return Collections.emptyList();
        }

        if (start.equals(target)) {
            List<String> path = new ArrayList<>();
            path.add(start);
            return path;
        }

        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> previousUser = new HashMap<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String currentUser = queue.remove();

            for (String nextUser : graph.getFollowingSet(currentUser)) {
                if (visited.contains(nextUser)) {
                    continue;
                }

                visited.add(nextUser);
                previousUser.put(nextUser, currentUser);

                if (nextUser.equals(target)) {
                    return rebuildPath(start, target, previousUser);
                }

                queue.add(nextUser);
            }
        }

        return Collections.emptyList();
    }

    /*
    ----------------
    Description:
    Calculates the number of follow edges in the shortest path between two users.

    Pre-condition:
    Both user IDs should refer to users that exist in the graph if a valid distance is expected.

    Post-condition:
    Returns the shortest distance, or -1 when no connection exists.
    ----------------
    */
    public int getShortestDistance(String startUserId, String targetUserId) {
        List<String> path = findShortestConnection(startUserId, targetUserId);
        if (path.isEmpty()) {
            return -1;
        }

        return path.size() - 1;
    }

    /*
    ----------------
    Description:
    Rebuilds internal derived data for this path finder.

    Pre-condition:
    The base data needed for rebuilding should already be loaded.

    Post-condition:
    Derived lookup structures are recalculated from the current stored data.
    ----------------
    */
    private List<String> rebuildPath(String start, String target, Map<String, String> previousUser) {
        List<String> path = new ArrayList<>();
        String current = target;

        while (current != null) {
            path.add(current);
            if (current.equals(start)) {
                break;
            }
            current = previousUser.get(current);
        }

        Collections.reverse(path);
        return path;
    }
}
