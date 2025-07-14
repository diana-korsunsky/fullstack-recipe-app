package hac.project.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enum representing the main categories for recipes.
 * Each category is associated with a Hebrew display name for UI display.
 */
@Getter
@AllArgsConstructor
public enum RecipeMainCategory {

    HOLIDAYS("חגים"),

    BAKERY("מאפים"),

    GENERAL("שונות"),

    MAIN_DISH("מנות עיקריות"),

    APPETIZERS("מנות ראשונות");

    /** Hebrew display name for showing to the user */
    private final String displayName;
}
