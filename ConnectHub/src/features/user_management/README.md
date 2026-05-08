
User Management Feature
=======================

This package implements the user management part of ConnectHub. It lets the
program create users, authenticate logins, delete users, search users by ID,
search users by username, edit profile information, prevent duplicate
usernames, validate strong passwords, and save/load users from `users.txt`.

Main Classes
------------

User
----

Location: `core.models.User`

The `User` model stores one user's profile data:

- `id`: unique user ID.
- `username`: unique username used for searching and login-style lookup.
- `name`: display name.
- `bio`: short profile description.
- `passwordHash`: salted PBKDF2 password hash used for login.

Data structures used:

- No complex data structure is needed inside one `User`.
- The model is one record that is stored and indexed by `UserStorage`.

UserStorage
-----------

Location: `features.user_management.UserStorage`

This class stores all users in memory and provides fast lookup by both ID and
username.

Data structures used:

- `HashMap<String, User> usersById`
  Used to find a user quickly by their ID.

- `HashMap<String, User> usersByUsername`
  Used to find a user quickly by their username. Usernames are stored with a
  lowercase key so searching is case-insensitive.

- `ArrayList<User> users`
  Used to store and display all users in the order they were added.

Why these structures:

- A `HashMap` gives fast average lookup for search operations.
- A second `HashMap` avoids scanning the whole list when searching by username.
- A `List` is useful for showing all users in a simple, predictable order.

UserManager
-----------

Location: `features.user_management.UserManager`

This class contains the main user operations:

- Create a new user.
- Authenticate login by username/user ID and password.
- Delete a user.
- Search by user ID.
- Search by username.
- Edit username, name, and bio.
- Reject duplicate usernames.
- Reject weak passwords.

Why this class exists:

- `UserManager` controls the business rules of the feature.
- It checks validation before changing storage.
- It returns operation results with a status, message, and optional user.

UserValidator
-------------

Location: `features.user_management.UserValidator`

This class validates user input before accounts are created or edited.

Validation rules:

- User ID cannot be empty.
- Username must be 3 to 20 characters.
- Username can contain letters, numbers, underscores, and dots.
- Name cannot be empty and must be 60 characters or less.
- Bio must be 160 characters or less.
- Password must be at least 8 characters.
- Password must contain uppercase, lowercase, number, and symbol.
- Password cannot contain spaces, the username, or the word `password`.

It also normalizes text by trimming spaces and normalizes usernames to lowercase
for duplicate checks and case-insensitive search.

UserFileHandler
---------------

Location: `features.user_management.UserFileHandler`

This class saves and loads users from `users.txt`.

Data structures used:

- `List<User>` when loading and saving users.

Why:

- The file is read line by line.
- Loaded users are collected into a list, then `UserStorage` indexes them in the
  two `HashMap` structures.

File format:

- Each user is saved as one `USER` line.
- Fields are separated by tabs.
- Name and bio are encoded using Base64 so spaces, commas, tabs, and special
  characters do not break the file format.
- Passwords are stored as hashes, not plain text.

Example structure:

```text
USER    user-1234abcd    alice    QWxpY2UgQWhtZWQ=    TG92ZXMgQ29ubmVjdEh1Yg==    PBKDF2WithHmacSHA256:65536:salt:hash
```

Older 5-column records without a password hash can still be loaded, but they
cannot authenticate until migrated because there is no password to verify.

UserMenu
--------

Location: `features.user_management.UserMenu`

This class gives a console menu for using the feature.

It allows the user to:

- Load users.
- Save users.
- Create users.
- Authenticate users.
- Delete users.
- Search user by ID.
- Search user by username.
- Edit user profile.
- Show all users.

Data structures used:

- It does not store the main data itself.
- It uses `UserStorage` and `UserManager`.

Why:

- The menu is only responsible for user interaction.
- The actual logic stays in the model, manager, validator, storage, and file
  handler classes.

Persistence File
----------------

The default file is:

- `data/users.txt`

If the program is run from a different directory, it also supports:

- `ConnectHub/data/users.txt`

Testing
-------

Compile the project from the `ConnectHub` folder:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })
```

Run the user management self-test:

```powershell
java -cp out features.user_management.UserMenu --self-test
```

If it prints this, the feature passed the test:

```text
User management self-test passed.
```

Manual Test Flow
----------------

Run the menu:

```powershell
java -cp out features.user_management.UserMenu
```

Suggested manual checks:

- Create a user.
- Try creating another user with the same username.
- Try creating a user with a weak password.
- Login with a wrong password.
- Login with the correct password.
- Search the user by ID.
- Search the user by username.
- Edit the username, name, and bio.
- Save users.
- Restart the menu and confirm users load from `users.txt`.
- Delete a user.
- Save again and confirm the deleted user does not return after loading.
