
package features.user_management;

import core.models.User;
import core.utils.PasswordHasher;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class UserFileHandler {
    private static final String USER_RECORD = "USER";

    public List<User> loadFromFile(Path filePath) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("filePath cannot be null");
        }
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        List<User> users = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\t", -1);
                if (!USER_RECORD.equals(parts[0])) {
                    throw new IOException("Invalid users.txt line " + lineNumber + ": expected USER record");
                }
                users.add(parseUser(parts, lineNumber));
            }
        }
        return users;
    }

    public int saveToFile(Path filePath, List<User> users) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("filePath cannot be null");
        }

        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        int savedUsers = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            if (users == null) {
                return 0;
            }

            for (User user : users) {
                writer.write(String.join("\t",
                        USER_RECORD,
                        user.getId(),
                        user.getUsername(),
                        encode(user.getName()),
                        encode(user.getBio()),
                        user.getPasswordHash() == null ? "" : user.getPasswordHash()));
                writer.newLine();
                savedUsers++;
            }
        }
        return savedUsers;
    }

    private User parseUser(String[] parts, int lineNumber) throws IOException {
        if (parts.length != 5 && parts.length != 6) {
            throw new IOException("Invalid users.txt line " + lineNumber
                    + ": expected USER,userId,username,name,bio,passwordHash");
        }

        String passwordHash = parts.length == 6 ? parts[5].trim() : "";
        if (!passwordHash.isEmpty() && !PasswordHasher.isHashString(passwordHash)) {
            throw new IOException("Invalid users.txt line " + lineNumber + ": invalid password hash format");
        }

        return new User(parts[1], parts[2], decode(parts[3]), decode(parts[4]), passwordHash);
    }

    private static String encode(String value) {
        String safeValue = value == null ? "" : value;
        return Base64.getEncoder().encodeToString(safeValue.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) throws IOException {
        try {
            return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw new IOException("Invalid Base64 value in users.txt", ex);
        }
    }
}
