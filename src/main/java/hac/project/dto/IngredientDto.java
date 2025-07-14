package hac.project.dto;

import lombok.*;

/**
 * Data Transfer Object (DTO) representing an ingredient used in a recipe.
 * This class is used for sending or receiving ingredient data in the application.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IngredientDto {

    /**
     * The unique identifier of the ingredient.
     */
    private Long id;

    /**
     * The name of the ingredient (e.g., "Sugar", "Flour").
     */
    private String name;

    /**
     * The unit of measurement for the ingredient (e.g., "grams", "cups").
     */
    private String unit;

    /**
     * The category to which the ingredient belongs (e.g., "Spices", "Dairy", "Vegetables").
     */
    private String category;
}
