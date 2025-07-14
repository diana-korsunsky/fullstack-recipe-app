package hac.project.model;

import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entity representing the relationship between a Recipe and an Ingredient.
 * Holds the quantity of a specific ingredient used in a given recipe.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RecipeIngredient {

    /**
     * Unique identifier for this recipe-ingredient relationship.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The recipe that uses this ingredient.
     */
    @ManyToOne
    @JoinColumn(name = "recipe_id")
    private Recipe recipe;

    /**
     * The ingredient used in the recipe.
     * Cascade type is MERGE to allow updating existing ingredient info.
     */
    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "ingredient_id")
    private Ingredient ingredient;

    /**
     * The amount of the ingredient required for the recipe.
     */
    private double quantity;
}
