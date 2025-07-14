package hac.project.model;

import hac.project.enums.Unit;
import hac.project.enums.IngredientCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.util.List;

/**
 * Represents an ingredient used in recipes.
 * Each ingredient has a unique Hebrew name, a unit of measurement, and a category.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Ingredient {

    /**
     * The unique identifier for the ingredient (auto-generated).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the ingredient.
     * Must be written in Hebrew letters only.
     * Cannot be blank and must be unique.
     */
    @NotBlank(message = "יש להזין שם רכיב")
    @Pattern(regexp = "^[ א-ת]+$", message = "יש להשתמש רק באותיות בעברית")
    @Column(unique = true)
    private String name;

    /**
     * The unit of measurement used for this ingredient (e.g., gram, cup, unit).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Unit unit;

    /**
     * The category this ingredient belongs to (e.g., vegetable, spice, meat).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IngredientCategory category;

    /**
     * List of recipe-ingredient associations where this ingredient is used.
     */
    @OneToMany(mappedBy = "ingredient")
    private List<RecipeIngredient> recipeIngredients;

}
