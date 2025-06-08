package hac.project.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RecipeMainCategory {
    HOLIDAYS("חגים"),
    BAKERY("מאפים"),
    GENERAL("שונות"),
    MAIN_DISH("מנות עיקריות"),
    APPETIZERS("מנות ראשונות");

    private final String displayName;
}