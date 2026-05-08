
package features.user_management;

/*
----------------
Class Description:
Represents the validation helper for user profile fields and passwords.

Main Responsibility:
Its main responsibility is to check whether user-related input follows the project rules.

Important Data Members:
Important data members include the minimum password length constant used by the password checks.

Project Role:
It fits into the overall project by protecting user creation and editing from invalid data.
----------------
*/
public class UserValidator {
    private static final int MIN_PASSWORD_LENGTH = 8;

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is valid id.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public boolean isValidId(String id) {
        return normalizeText(id) != null;
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is valid username.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public boolean isValidUsername(String username) {
        String normalized = normalizeText(username);
        if (normalized == null || normalized.length() < 3 || normalized.length() > 20) {
            return false;
        }

        for (int index = 0; index < normalized.length(); index++) {
            char current = normalized.charAt(index);
            if (!Character.isLetterOrDigit(current) && current != '_' && current != '.') {
                return false;
            }
        }
        return true;
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is valid name.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public boolean isValidName(String name) {
        String normalized = normalizeText(name);
        return normalized != null && normalized.length() <= 60;
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is valid bio.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public boolean isValidBio(String bio) {
        return bio == null || bio.trim().length() <= 160;
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is strong password.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public boolean isStrongPassword(String password, String username) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return false;
        }

        String usernameKey = normalizeUsernameKey(username);
        if (usernameKey != null && password.toLowerCase().contains(usernameKey)) {
            return false;
        }
        if (password.toLowerCase().contains("password")) {
            return false;
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSymbol = false;

        for (int index = 0; index < password.length(); index++) {
            char current = password.charAt(index);
            if (Character.isWhitespace(current)) {
                return false;
            }
            if (Character.isUpperCase(current)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(current)) {
                hasLowercase = true;
            } else if (Character.isDigit(current)) {
                hasDigit = true;
            } else {
                hasSymbol = true;
            }
        }

        return hasUppercase && hasLowercase && hasDigit && hasSymbol;
    }

    /*
    ----------------
    Description:
    Returns the password rules used by this user validator.

    Pre-condition:
    None.

    Post-condition:
    The requested password rules is returned and the object state is not changed.
    ----------------
    */
    public String getPasswordRules() {
        return "Password must be at least 8 characters and include uppercase, lowercase, number, "
                + "and symbol. It cannot contain spaces, the username, or the word password.";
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
    Normalizes the provided username key value into the format expected by the project.

    Pre-condition:
    None.

    Post-condition:
    Returns a cleaned version of the username key value, or null/empty output when the input is not usable.
    ----------------
    */
    public static String normalizeUsernameKey(String username) {
        String normalized = normalizeText(username);
        return normalized == null ? null : normalized.toLowerCase();
    }
}
