package hac.project.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum BooksCategory {
    BREAKFAST("ארוחות בוקר"),
    VEGETABLE("ירקות"),
    DESSERTS("קינוחים"),
    BAKERY("מאפים ולחמים"),
    HEALTHY("בריא"),
    VEGAN("טבעוני"),
    VEGETARIAN("צמחוני"),
    MEAT_AND_FISH("בשר ודגים"),
    ASIAN("אוכל אסיאתי"),
    ITALIAN("אוכל איטלקי"),
    MIDDLE_EASTERN("אוכל מזרחי"),
    AMERICAN("אוכל אמריקאי"),
    SOUPS("מרקים ונזידים"),
    INTERNATIONAL("מטבח עולמי"),
    QUICK_MEALS("בישול מהיר"),
    HOLIDAYS("ארוחות חג"),
    KIDS("בישול לילדים"),
    GOURMET("בישול גורמה"),
    BUDGET("בישול בתקציב נמוך");
    private final String displayName;
}
