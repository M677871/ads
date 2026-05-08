
package core.models;

import java.util.Objects;

/*
----------------
Class Description:
Represents a user account in the ConnectHub system.

Main Responsibility:
Its main responsibility is to store the core profile data for one user.

Important Data Members:
Important data members include the user ID, username, display name, bio, and password hash.

Project Role:
It fits into the overall project as the main model used by authentication, profile management, and social graph features.
----------------
*/
public class User {
    private final String id;
    private String username;
    private String name;
    private String bio;
    private String passwordHash;

    /*
    ----------------
    Description:
    Creates a new User object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new User instance is created with its internal fields initialized.
    ----------------
    */
    public User(String id, String username, String name, String bio) {
        this(id, username, name, bio, "");
    }

    /*
    ----------------
    Description:
    Creates a new User object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new User instance is created with its internal fields initialized.
    ----------------
    */
    public User(String id, String username, String name, String bio, String passwordHash) {
        this.id = requireText(id, "id");
        this.username = requireText(username, "username");
        this.name = requireText(name, "name");
        this.bio = normalizeNullableText(bio);
        this.passwordHash = normalizeNullableText(passwordHash);
    }

    /*
    ----------------
    Description:
    Returns the id used by this user.

    Pre-condition:
    None.

    Post-condition:
    The requested id is returned and the object state is not changed.
    ----------------
    */
    public String getId() {
        return id;
    }

    /*
    ----------------
    Description:
    Returns the username used by this user.

    Pre-condition:
    None.

    Post-condition:
    The requested username is returned and the object state is not changed.
    ----------------
    */
    public String getUsername() {
        return username;
    }

    /*
    ----------------
    Description:
    Updates the username stored in this user.

    Pre-condition:
    The provided value should be valid for the field being updated.

    Post-condition:
    The stored username is updated to match the provided value.
    ----------------
    */
    public void setUsername(String username) {
        this.username = requireText(username, "username");
    }

    /*
    ----------------
    Description:
    Returns the name used by this user.

    Pre-condition:
    None.

    Post-condition:
    The requested name is returned and the object state is not changed.
    ----------------
    */
    public String getName() {
        return name;
    }

    /*
    ----------------
    Description:
    Updates the name stored in this user.

    Pre-condition:
    The provided value should be valid for the field being updated.

    Post-condition:
    The stored name is updated to match the provided value.
    ----------------
    */
    public void setName(String name) {
        this.name = requireText(name, "name");
    }

    /*
    ----------------
    Description:
    Returns the bio used by this user.

    Pre-condition:
    None.

    Post-condition:
    The requested bio is returned and the object state is not changed.
    ----------------
    */
    public String getBio() {
        return bio;
    }

    /*
    ----------------
    Description:
    Updates the bio stored in this user.

    Pre-condition:
    The provided value should be valid for the field being updated.

    Post-condition:
    The stored bio is updated to match the provided value.
    ----------------
    */
    public void setBio(String bio) {
        this.bio = normalizeNullableText(bio);
    }

    /*
    ----------------
    Description:
    Returns the password hash used by this user.

    Pre-condition:
    None.

    Post-condition:
    The requested password hash is returned and the object state is not changed.
    ----------------
    */
    public String getPasswordHash() {
        return passwordHash;
    }

    /*
    ----------------
    Description:
    Updates the password hash stored in this user.

    Pre-condition:
    The provided value should be valid for the field being updated.

    Post-condition:
    The stored password hash is updated to match the provided value.
    ----------------
    */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = normalizeNullableText(passwordHash);
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by has password hash.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public boolean hasPasswordHash() {
        return !passwordHash.isEmpty();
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
        return id + " | @" + username + " | " + name + " | " + bio;
    }

    /*
    ----------------
    Description:
    Compares this object with another object for logical equality.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the other object represents the same logical value; otherwise returns false.
    ----------------
    */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof User)) {
            return false;
        }
        User user = (User) other;
        return id.equals(user.id);
    }

    /*
    ----------------
    Description:
    Computes the hash code for this object.

    Pre-condition:
    None.

    Post-condition:
    Returns an integer hash code based on the current object state.
    ----------------
    */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /*
    ----------------
    Description:
    Validates that the required value or condition is present before continuing.

    Pre-condition:
    The required input should be supplied for validation.

    Post-condition:
    Returns the validated value or throws an exception when the requirement is not met.
    ----------------
    */
    private static String requireText(String value, String fieldName) {
        String normalized = normalizeNullableText(value);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return normalized;
    }

    /*
    ----------------
    Description:
    Normalizes the provided nullable text value into the format expected by the project.

    Pre-condition:
    None.

    Post-condition:
    Returns a cleaned version of the nullable text value, or null/empty output when the input is not usable.
    ----------------
    */
    private static String normalizeNullableText(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}
