
package features.user_management;

public class UserValidator {
    private static final int MIN_PASSWORD_LENGTH = 8;

    public boolean isValidId(String id) {
        return normalizeText(id) != null;
    }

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

    public boolean isValidName(String name) {
        String normalized = normalizeText(name);
        return normalized != null && normalized.length() <= 60;
    }

    public boolean isValidBio(String bio) {
        return bio == null || bio.trim().length() <= 160;
    }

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

    public String getPasswordRules() {
        return "Password must be at least 8 characters and include uppercase, lowercase, number, "
                + "and symbol. It cannot contain spaces, the username, or the word password.";
    }

    public static String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String normalizeUsernameKey(String username) {
        String normalized = normalizeText(username);
        return normalized == null ? null : normalized.toLowerCase();
    }
}
