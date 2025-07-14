package hac.project.controllers.admin;

import hac.project.dto.RecipeIngredientFormDTO;
import hac.project.model.Recipe;
import hac.project.service.RecipeIngredientService;
import hac.project.service.RecipeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for managing recipe ingredients and deleting recipes.
 * This controller is intended for admin use only.
 */

@RestController("AdminRecipeIngredientRestController")
@RequestMapping("admin/api/recipe")
public class RecipeIngredientRestController {

    @Autowired
    private RecipeIngredientService recipeIngredientService;

    @Autowired
    private RecipeService recipeService;

    /**
     * Saves the list of ingredients associated with a specific recipe.
     *
     * @param recipeId      the ID of the recipe
     * @param ingredientDTOs list of ingredient data to be saved
     * @return a success message if the ingredients were saved successfully
     * @throws IllegalArgumentException if the list is null or empty
     */
    @PostMapping("/{recipeId}/ingredients")
    public ResponseEntity<?> saveIngredients(
            @PathVariable("recipeId") Long recipeId,
            @RequestBody @Valid List<RecipeIngredientFormDTO> ingredientDTOs) {

        if (ingredientDTOs == null || ingredientDTOs.isEmpty()) {
            throw new IllegalArgumentException("חייבים לבחור לפחות מצרך אחד");
        }

        recipeIngredientService.saveIngredientsFromDto(recipeId, ingredientDTOs);
        return ResponseEntity.ok(Map.of("message", "המצרכים נשמרו בהצלחה"));
    }

    /**
     * Deletes a recipe by its ID.
     *
     * @param id the ID of the recipe to delete
     * @throws IllegalArgumentException if the recipe does not exist
     */
    @DeleteMapping("{id}")
    @ResponseBody
    public void deleteRecipe(@PathVariable Long id) {
        Recipe recipe = recipeService.getRecipeById(id);
        if (recipe == null) {
            throw new IllegalArgumentException("המתכון לא נמצא");
        }
        recipeService.deleteById(id);
    }

}
