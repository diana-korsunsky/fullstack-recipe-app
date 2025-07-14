package hac.project.dto;

import lombok.*;

/**
 * Data Transfer Object (DTO) representing a specific ingredient used in a recipe,
 * along with its quantity and unit of measurement.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RecipeIngredientDto {

    /**
     * The unique identifier of the ingredient.
     */
    private Long ingredientId;

    /**
     * The name of the ingredient (e.g., "Flour", "Salt").
     */
    private String ingredientName;

    /**
     * The quantity of the ingredient required for the recipe.
     */
    private double quantity;

    /**
     * The unit of measurement for the quantity (e.g., "grams", "tablespoons").
     */
    private String unit;
}
