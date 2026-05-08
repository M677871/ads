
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

/*
----------------
Class Description:
Represents the file access helper for user records.

Main Responsibility:
Its main responsibility is to read users from the text file format and write them back safely.

Important Data Members:
Important data members include the USER record marker used to validate file lines.

Project Role:
It fits into the overall project as the persistence component used by UserStorage.
----------------
*/
public class UserFileHandler {
    private static final String USER_RECORD = "USER";

    /*
    ----------------
    Description:
    Loads data needed by this user file handler from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Saves the current data managed by this user file handler to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Parses input data and converts it into the user representation needed by this class.

    Pre-condition:
    The provided text or record parts should follow the expected format.

    Post-condition:
    Returns the parsed user value or throws an error if the input format is invalid.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Performs the encode operation for this user file handler.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static String encode(String value) {
        String safeValue = value == null ? "" : value;
        return Base64.getEncoder().encodeToString(safeValue.getBytes(StandardCharsets.UTF_8));
    }

    /*
    ----------------
    Description:
    Performs the decode operation for this user file handler.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static String decode(String value) throws IOException {
        try {
            return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw new IOException("Invalid Base64 value in users.txt", ex);
        }
    }
}
