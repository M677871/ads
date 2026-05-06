
package features.social_graph;

import java.util.List;

public class FollowManager {
    public enum FollowStatus {
        SUCCESS,
        INVALID_USER_ID,
        USER_NOT_FOUND,
        SELF_FOLLOW,
        ALREADY_FOLLOWING,
        NOT_FOLLOWING
    }

    public static final class FollowOperationResult {
        private final FollowStatus status;
        private final String message;

        private FollowOperationResult(FollowStatus status, String message) {
            this.status = status;
            this.message = message;
        }

        public FollowStatus getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public boolean isSuccess() {
            return status == FollowStatus.SUCCESS;
        }

        @Override
        public String toString() {
            return message;
        }
    }

    private final SocialGraph graph;

    public FollowManager(SocialGraph graph) {
        this.graph = graph;
    }

    public FollowOperationResult followUser(String followerId, String followeeId) {
        String normalizedFollowerId = SocialGraph.normalizeUserId(followerId);
        String normalizedFolloweeId = SocialGraph.normalizeUserId(followeeId);

        FollowOperationResult validationResult = validateUsersForFollow(normalizedFollowerId, normalizedFolloweeId);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }

        if (graph.isFollowing(normalizedFollowerId, normalizedFolloweeId)) {
            return result(FollowStatus.ALREADY_FOLLOWING,
                    normalizedFollowerId + " already follows " + normalizedFolloweeId + ".");
        }

        graph.follow(normalizedFollowerId, normalizedFolloweeId);
        return result(FollowStatus.SUCCESS,
                normalizedFollowerId + " now follows " + normalizedFolloweeId + ".");
    }

    public FollowOperationResult unfollowUser(String followerId, String followeeId) {
        String normalizedFollowerId = SocialGraph.normalizeUserId(followerId);
        String normalizedFolloweeId = SocialGraph.normalizeUserId(followeeId);

        if (normalizedFollowerId == null || normalizedFolloweeId == null) {
            return result(FollowStatus.INVALID_USER_ID, "User IDs cannot be empty.");
        }

        if (!graph.userExists(normalizedFollowerId) || !graph.userExists(normalizedFolloweeId)) {
            return result(FollowStatus.USER_NOT_FOUND, "Both users must exist before unfollowing.");
        }

        if (!graph.isFollowing(normalizedFollowerId, normalizedFolloweeId)) {
            return result(FollowStatus.NOT_FOLLOWING,
                    normalizedFollowerId + " does not follow " + normalizedFolloweeId + ".");
        }

        graph.unfollow(normalizedFollowerId, normalizedFolloweeId);
        return result(FollowStatus.SUCCESS,
                normalizedFollowerId + " unfollowed " + normalizedFolloweeId + ".");
    }

    public List<String> getUsersFollowedBy(String userId) {
        return graph.getFollowing(userId);
    }

    public List<String> getFollowersOf(String userId) {
        return graph.getFollowers(userId);
    }

    public boolean registerUser(String userId) {
        return graph.addUser(userId);
    }

    public boolean deleteUser(String userId) {
        return graph.removeUser(userId);
    }

    private FollowOperationResult validateUsersForFollow(String followerId, String followeeId) {
        if (followerId == null || followeeId == null) {
            return result(FollowStatus.INVALID_USER_ID, "User IDs cannot be empty.");
        }

        if (followerId.equals(followeeId)) {
            return result(FollowStatus.SELF_FOLLOW, "A user cannot follow themselves.");
        }

        if (!graph.userExists(followerId) || !graph.userExists(followeeId)) {
            return result(FollowStatus.USER_NOT_FOUND, "Both users must exist before following.");
        }

        return result(FollowStatus.SUCCESS, "Validation passed.");
    }

    private static FollowOperationResult result(FollowStatus status, String message) {
        return new FollowOperationResult(status, message);
    }
}
