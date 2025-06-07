package hac.project.enums;

import lombok.*;

@AllArgsConstructor
@Getter
public enum Unit {
    GRAM("גרם"),
    KILOGRAM("קילוגרם"),
    CUP("כוס"),
    TABLESPOON("כף"),
    TEASPOON("כפית"),
    UNIT("יחידה");

    private final String displayName;



}
