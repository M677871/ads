
package core.utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/*
----------------
Class Description:
Represents a utility class for making sorted copies of lists and limiting result sizes.

Main Responsibility:
Its main responsibility is to support reusable sorting behavior without changing the original list.

Important Data Members:
This class stores no instance data because all helper methods are static.

Project Role:
It fits into the overall project by helping feed and ranking features return ordered results.
----------------
*/
public final class SortHelper {
    /*
    ----------------
    Description:
    Creates a new SortHelper object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new SortHelper instance is created with its internal fields initialized.
    ----------------
    */
    private SortHelper() {
        // Utility class.
    }

    /*
    ----------------
    Description:
    Sorts data according to the ed copy rule used by this class.

    Pre-condition:
    The provided collection should be available for sorting.

    Post-condition:
    Returns sorted results without changing the intended meaning of the stored data.
    ----------------
    */
    public static <T> List<T> sortedCopy(List<T> values, Comparator<? super T> comparator) {
        List<T> copy = new ArrayList<>();
        if (values != null) {
            copy.addAll(values);
        }
        copy.sort(comparator);
        return copy;
    }

    /*
    ----------------
    Description:
    Performs the limit operation for this sort helper.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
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
