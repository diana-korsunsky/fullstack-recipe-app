package hac.project.enums;

import lombok.*;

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

    private final String displayName;

}
