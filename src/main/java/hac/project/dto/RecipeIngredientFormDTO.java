package hac.project.dto;

import lombok.*;

/**
 * Data Transfer Object (DTO) used for submitting ingredient information
 * as part of a recipe form (e.g., during recipe creation or editing).
 * Contains only the ingredient ID and the quantity used.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RecipeIngredientFormDTO {

    /**
     * The ID of the selected ingredient.
     */
    private Long ingredientId;

    /**
     * The quantity of this ingredient to be used in the recipe.
     */
    private double quantity;
}
