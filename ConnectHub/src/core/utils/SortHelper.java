
package core.utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class SortHelper {
    private SortHelper() {
        // Utility class.
    }

    public static <T> List<T> sortedCopy(List<T> values, Comparator<? super T> comparator) {
        List<T> copy = new ArrayList<>();
        if (values != null) {
            copy.addAll(values);
        }
        copy.sort(comparator);
        return copy;
    }

    public static <T> List<T> limit(List<T> values, int limit) {
        if (values == null) {
            return new ArrayList<>();
        }
        if (limit <= 0 || values.size() <= limit) {
            return new ArrayList<>(values);
        }
        return new ArrayList<>(values.subList(0, limit));
    }
}
