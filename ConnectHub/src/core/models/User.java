
package core.models;

import java.util.Objects;

public class User {
    private final String id;
    private String username;
    private String name;
    private String bio;
    private String passwordHash;

    public User(String id, String username, String name, String bio) {
        this(id, username, name, bio, "");
    }

    public User(String id, String username, String name, String bio, String passwordHash) {
        this.id = requireText(id, "id");
        this.username = requireText(username, "username");
        this.name = requireText(name, "name");
        this.bio = normalizeNullableText(bio);
        this.passwordHash = normalizeNullableText(passwordHash);
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = requireText(username, "username");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "name");
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = normalizeNullableText(bio);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = normalizeNullableText(passwordHash);
    }

    public boolean hasPasswordHash() {
        return !passwordHash.isEmpty();
    }

    @Override
    public String toString() {
        return id + " | @" + username + " | " + name + " | " + bio;
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    private static String requireText(String value, String fieldName) {
        String normalized = normalizeNullableText(value);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return normalized;
    }

    private static String normalizeNullableText(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}
