package hac.project.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enum representing standard units of measurement used in recipes.
 * Each unit is associated with a Hebrew display name for user-friendly UI display.
 */
@AllArgsConstructor
@Getter
public enum Unit {

    GRAM("גרם"),

    KILOGRAM("קילוגרם"),

    CUP("כוס"),

    TABLESPOON("כף"),

    TEASPOON("כפית"),

    UNIT("יחידה");

    /** Hebrew display name for use in UI */
    private final String displayName;

    /**
     * Converts a Hebrew display name to the corresponding Unit enum.
     *
     * @param displayName the display name in Hebrew
     * @return the matching Unit enum
     * @throws IllegalArgumentException if no matching unit is found
     */
    public static Unit fromDisplayName(String displayName) {
        for (Unit unit : values()) {
            if (unit.getDisplayName().equals(displayName)) {
                return unit;
            }
        }
        throw new IllegalArgumentException("יחידה לא חוקית: " + displayName);
    }
}
