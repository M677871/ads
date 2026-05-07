
package core.utils;

import java.util.UUID;

public final class IdGenerator {
    private IdGenerator() {
        // Utility class.
    }

    public static String nextId(String prefix) {
        String safePrefix = InputValidator.normalizeText(prefix);
        if (safePrefix == null) {
            throw new IllegalArgumentException("prefix cannot be empty");
        }
        return safePrefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
