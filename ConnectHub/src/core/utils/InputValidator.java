
package core.utils;

public final class InputValidator {
    private InputValidator() {
        // Utility class.
    }

    public static String normalizeText(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static boolean isBlank(String value) {
        return normalizeText(value) == null;
    }

    public static Integer tryParseInt(String value) {
        String normalized = normalizeText(value);
        if (normalized == null) {
            return null;
        }

        try {
            return Integer.parseInt(normalized);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static boolean isIntInRange(String value, int min, int max) {
        Integer parsed = tryParseInt(value);
        return parsed != null && parsed >= min && parsed <= max;
    }
}
