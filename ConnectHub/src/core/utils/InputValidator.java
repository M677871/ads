
package core.utils;

/*
----------------
Class Description:
Represents a utility class for small input validation and normalization tasks.

Main Responsibility:
Its main responsibility is to clean text input and safely parse menu values.

Important Data Members:
This class stores no instance data because all helper methods are static.

Project Role:
It fits into the overall project by supporting safe console input handling across the application.
----------------
*/
public final class InputValidator {
    /*
    ----------------
    Description:
    Creates a new InputValidator object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new InputValidator instance is created with its internal fields initialized.
    ----------------
    */
    private InputValidator() {
        // Utility class.
    }

    /*
    ----------------
    Description:
    Normalizes the provided text value into the format expected by the project.

    Pre-condition:
    None.

    Post-condition:
    Returns a cleaned version of the text value, or null/empty output when the input is not usable.
    ----------------
    */
    public static String normalizeText(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is blank.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public static boolean isBlank(String value) {
        return normalizeText(value) == null;
    }

    /*
    ----------------
    Description:
    Checks the provided values for the rule described by try parse int.

    Pre-condition:
    None.

    Post-condition:
    Returns whether the given input satisfies the validation rule.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is int in range.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public static boolean isIntInRange(String value, int min, int max) {
        Integer parsed = tryParseInt(value);
        return parsed != null && parsed >= min && parsed <= max;
    }
}
