package hac.project.service;

import hac.project.dto.RecipeIngredientFormDTO;
import hac.project.dto.RecipeIngredientDto;
import hac.project.model.Ingredient;
import hac.project.model.Recipe;
import hac.project.model.RecipeIngredient;
import hac.project.repo.IngredientRepository;
import hac.project.repo.RecipeIngredientRepository;
import hac.project.repo.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing the relationship between recipes and their ingredients.
 */
@Service
public class RecipeIngredientService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private RecipeIngredientRepository recipeIngredientRepository;

    /**
     * Saves a list of ingredients for a given recipe by replacing any existing entries.
     *
     * @param recipeId the ID of the recipe to update
     * @param dtos the list of ingredient DTOs containing ingredient ID and quantity
     * @throws IllegalArgumentException if the recipe or any ingredient is not found,
     *                                  or if the quantity is invalid
     */
    @Transactional
    public void saveIngredientsFromDto(Long recipeId, List<RecipeIngredientFormDTO> dtos) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new IllegalArgumentException("מתכון לא נמצא"));

        // Delete all existing ingredients for this recipe
        recipeIngredientRepository.deleteByRecipeId(recipeId);

        List<RecipeIngredient> recipeIngredients = new ArrayList<>();

        for (RecipeIngredientFormDTO dto : dtos) {
            if (dto.getQuantity() <= 0) {
                throw new IllegalArgumentException("כמות לא תקינה עבור מצרך " + dto.getIngredientId());
            }

            Ingredient ingredient = ingredientRepository.findById(dto.getIngredientId())
                    .orElseThrow(() -> new IllegalArgumentException("מצרך עם מזהה " + dto.getIngredientId() + " לא נמצא"));

            RecipeIngredient ri = new RecipeIngredient();
            ri.setRecipe(recipe);
            ri.setIngredient(ingredient);
            ri.setQuantity(dto.getQuantity());

            recipeIngredients.add(ri);
        }

        recipeIngredientRepository.saveAll(recipeIngredients);
    }

    /**
     * Retrieves all ingredient relations (with full objects) for a given recipe.
     *
     * @param recipeId the ID of the recipe
     * @return a list of RecipeIngredient entities
     */
    public List<RecipeIngredient> getIngredientsByRecipeId(Long recipeId) {
        return recipeIngredientRepository.findByRecipeId(recipeId);
    }

    /**
     * Retrieves a list of DTOs representing ingredients and their quantities
     * for a specific recipe.
     *
     * @param recipeId the ID of the recipe
     * @return a list of RecipeIngredientDto containing ingredient details
     */
    public List<RecipeIngredientDto> findByRecipeId(Long recipeId) {
        return recipeIngredientRepository.findByRecipeId(recipeId).stream()
                .map(ri -> new RecipeIngredientDto(
                        ri.getIngredient().getId(),
                        ri.getIngredient().getName(),
                        ri.getQuantity(),
                        ri.getIngredient().getUnit().getDisplayName()))
                .toList();
    }


}
