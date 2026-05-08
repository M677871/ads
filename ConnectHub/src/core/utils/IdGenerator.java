
package core.utils;

import java.util.UUID;

/*
----------------
Class Description:
Represents a utility class that generates short IDs with a prefix.

Main Responsibility:
Its main responsibility is to create readable identifiers for stored objects.

Important Data Members:
This class stores no instance data because all helper methods are static.

Project Role:
It fits into the overall project as a reusable helper for creating IDs when needed.
----------------
*/
public final class IdGenerator {
    /*
    ----------------
    Description:
    Creates a new IdGenerator object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new IdGenerator instance is created with its internal fields initialized.
    ----------------
    */
    private IdGenerator() {
        // Utility class.
    }

    /*
    ----------------
    Description:
    Performs the next id operation for this id generator.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public static String nextId(String prefix) {
        String safePrefix = InputValidator.normalizeText(prefix);
        if (safePrefix == null) {
            throw new IllegalArgumentException("prefix cannot be empty");
        }
        return safePrefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
