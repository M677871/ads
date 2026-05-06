
package features.user_management;

public class UserValidator {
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
