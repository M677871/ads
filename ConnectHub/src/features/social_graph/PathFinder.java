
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

public class PathFinder {
    private final SocialGraph graph;

    public PathFinder(SocialGraph graph) {
        this.graph = graph;
    }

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

    public int getShortestDistance(String startUserId, String targetUserId) {
        List<String> path = findShortestConnection(startUserId, targetUserId);
        if (path.isEmpty()) {
            return -1;
        }

        return path.size() - 1;
    }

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
