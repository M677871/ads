
# Team Work Division

## Miled - Social Graph

Responsible for:

- Store follow relationships.
- Follow user.
- Unfollow user.
- Show followers and following.
- Suggest users to follow.
- Find shortest connection between users using BFS.
- Save/load follow relationships from `data/follows.txt`.

Main files:

- `src/features/social_graph/SocialGraph.java`
- `src/features/social_graph/FollowManager.java`
- `src/features/social_graph/SuggestionEngine.java`
- `src/features/social_graph/PathFinder.java`
- `src/features/social_graph/GraphStorage.java`
- `src/features/social_graph/GraphFileHandler.java`
- `src/features/social_graph/SocialMenu.java`

Data structures:

- adjacency-list graph
- `HashMap`
- `Set`
- `Queue`
- BFS visited set and previous-node map

## Hussam - Posts And Hashtags

Responsible for:

- Create posts.
- Delete posts.
- Like posts.
- Add comments.
- Search by hashtag.
- Trending hashtags.
- Save/load posts, comments, likes, and hashtag index.

Main files:

- `src/features/posts_and_hashtags/PostManager.java`
- `src/features/posts_and_hashtags/PostStorage.java`
- `src/features/posts_and_hashtags/CommentManager.java`
- `src/features/posts_and_hashtags/HashtagIndex.java`
- `src/features/posts_and_hashtags/TrendingAnalyzer.java`
- `src/features/posts_and_hashtags/PostFileHandler.java`
- `src/features/posts_and_hashtags/HashtagFileHandler.java`
- `src/features/posts_and_hashtags/PostMenu.java`

Data structures:

- `HashMap`
- `Map<String, List<String>>`
- `ArrayList`
- `LinkedHashSet`
- sorting with comparators

## Mohammed - User Management

Responsible for:

- Register user accounts.
- Prevent duplicate usernames.
- Validate username, profile fields, and passwords.
- Login authentication.
- Search users by ID and username.
- Edit profile information.
- Delete users.
- Save/load users from `data/users.txt`.

Main files:

- `src/core/models/User.java`
- `src/core/utils/PasswordHasher.java`
- `src/features/user_management/UserManager.java`
- `src/features/user_management/UserStorage.java`
- `src/features/user_management/UserValidator.java`
- `src/features/user_management/UserFileHandler.java`
- `src/features/user_management/UserMenu.java`

Data structures:

- `HashMap`
- `ArrayList`

Security work:

- strong password validation
- PBKDF2 salted password hashing
- no plain-text password storage

## Yasser - Integration, Testing, Menu, And Report

Responsible for:

- Main console menu.
- Session management.
- Login/logout flow.
- Connect all feature modules.
- Load sample demo data.
- Save/load all feature data together.
- Test full user flow.
- Write documentation and demo script.

Main files:

- `src/app/ConnectHubApp.java`
- `src/app/MainMenu.java`
- `src/app/SessionManager.java`
- `src/app/AppConfig.java`
- `README.md`
- `docs/*.md`

QA coverage:

- register
- duplicate username
- weak password
- wrong password
- correct password
- logout
- protected features while logged out
- save/load persistence
