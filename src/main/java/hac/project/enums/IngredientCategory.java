package hac.project.enums;

import lombok.*;

/**
 * Enum representing various categories for ingredients used in recipes.
 * Each category has a corresponding display name in Hebrew.
 */
@AllArgsConstructor
@Getter
public enum IngredientCategory {

    VEGETABLE("ירק"),

    FRUIT("פרי"),

    BAKERY("אפיה"),

    MEAT("בשר"),

    CHICKEN("עוף"),

    FISH("דג"),

    DRY_PRODUCT("מוצר יבש"),

    DAIRY("חלב"),

    SPICE("תבלין"),

    SAUCE("רוטב"),

    LEGUME("קטניות"),

    BEVERAGE("משקה"),

    READY_PRODUCT("מוצר מוכן"),


    OTHER("אחר");

    /** Hebrew name for display purposes */
    private final String displayName;

    /**
     * Returns the corresponding IngredientCategory enum from a Hebrew display name.
     *
     * @param displayName the Hebrew display name of the category
     * @return matching IngredientCategory
     * @throws IllegalArgumentException if the display name is invalid
     */
    public static IngredientCategory fromDisplayName(String displayName) {
        for (IngredientCategory cat : values()) {
            if (cat.getDisplayName().equals(displayName)) {
                return cat;
            }
        }
        throw new IllegalArgumentException("קטגוריה לא חוקית: " + displayName);
    }
}
