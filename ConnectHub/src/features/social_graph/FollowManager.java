
package features.social_graph;

import java.util.List;

/*
----------------
Class Description:
Represents the business-logic layer for follow and unfollow actions.

Main Responsibility:
Its main responsibility is to validate user IDs and update the social graph with meaningful status results.

Important Data Members:
Important data members include the SocialGraph reference used to check and change follow relationships.

Project Role:
It fits into the overall project as the controller for social-graph relationship updates.
----------------
*/
public class FollowManager {
    /*
    ----------------
    Class Description:
    Represents the possible status values returned by follow operations.

    Main Responsibility:
    Its main responsibility is to label the outcome of following and unfollowing users.

    Important Data Members:
    This enum does not store custom fields because each constant itself represents a result state.

    Project Role:
    It fits into the overall project by giving FollowManager a consistent way to report relationship outcomes.
    ----------------
    */
    public enum FollowStatus {
        SUCCESS,
        INVALID_USER_ID,
        USER_NOT_FOUND,
        SELF_FOLLOW,
        ALREADY_FOLLOWING,
        NOT_FOLLOWING
    }

    /*
    ----------------
    Class Description:
    Represents the result of a follow-related operation.

    Main Responsibility:
    Its main responsibility is to bundle together the status and message returned by FollowManager.

    Important Data Members:
    Important data members include the status field and the message field.

    Project Role:
    It fits into the overall project by providing structured responses from social-graph business logic.
    ----------------
    */
    public static final class FollowOperationResult {
        private final FollowStatus status;
        private final String message;

        /*
        ----------------
        Description:
        Creates a new FollowOperationResult object and initializes the data it needs to work.

        Pre-condition:
        None.

        Post-condition:
        A new FollowOperationResult instance is created with its internal fields initialized.
        ----------------
        */
        private FollowOperationResult(FollowStatus status, String message) {
            this.status = status;
            this.message = message;
        }

        /*
        ----------------
        Description:
        Returns the status used by this follow operation result.

        Pre-condition:
        None.

        Post-condition:
        The requested status is returned and the object state is not changed.
        ----------------
        */
        public FollowStatus getStatus() {
            return status;
        }

        /*
        ----------------
        Description:
        Returns the message used by this follow operation result.

        Pre-condition:
        None.

        Post-condition:
        The requested message is returned and the object state is not changed.
        ----------------
        */
        public String getMessage() {
            return message;
        }

        /*
        ----------------
        Description:
        Checks whether this operation satisfies the condition described by is success.

        Pre-condition:
        None.

        Post-condition:
        Returns true when the condition is satisfied; otherwise returns false.
        ----------------
        */
        public boolean isSuccess() {
            return status == FollowStatus.SUCCESS;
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
            return message;
        }
    }

    private final SocialGraph graph;

    /*
    ----------------
    Description:
    Creates a new FollowManager object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new FollowManager instance is created with its internal fields initialized.
    ----------------
    */
    public FollowManager(SocialGraph graph) {
        this.graph = graph;
    }

    /*
    ----------------
    Description:
    Performs the follow user operation in the social graph.

    Pre-condition:
    The referenced user IDs should be provided and valid for the requested action.

    Post-condition:
    The follow relationship is updated when allowed, and the operation result is returned.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Performs the unfollow user operation in the social graph.

    Pre-condition:
    The referenced user IDs should be provided and valid for the requested action.

    Post-condition:
    The follow relationship is updated when allowed, and the operation result is returned.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Returns the users followed by used by this follow manager.

    Pre-condition:
    None.

    Post-condition:
    The requested users followed by is returned and the object state is not changed.
    ----------------
    */
    public List<String> getUsersFollowedBy(String userId) {
        return graph.getFollowing(userId);
    }

    /*
    ----------------
    Description:
    Returns the followers of used by this follow manager.

    Pre-condition:
    None.

    Post-condition:
    The requested followers of is returned and the object state is not changed.
    ----------------
    */
    public List<String> getFollowersOf(String userId) {
        return graph.getFollowers(userId);
    }

    /*
    ----------------
    Description:
    Performs the register user operation for this follow manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public boolean registerUser(String userId) {
        return graph.addUser(userId);
    }

    /*
    ----------------
    Description:
    Deletes the requested user through this follow manager.

    Pre-condition:
    The target item should exist if a successful delete is expected.

    Post-condition:
    The target user is removed when it is found, and the operation result is returned.
    ----------------
    */
    public boolean deleteUser(String userId) {
        return graph.removeUser(userId);
    }

    /*
    ----------------
    Description:
    Performs the validate users for follow operation for this follow manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Performs the result operation for this follow manager.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static FollowOperationResult result(FollowStatus status, String message) {
        return new FollowOperationResult(status, message);
    }
}
