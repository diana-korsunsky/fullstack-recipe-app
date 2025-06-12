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

import java.util.ArrayList;
import java.util.List;

@Service
public class RecipeIngredientService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private RecipeIngredientRepository recipeIngredientRepository;

    /**
     * שומר את רשימת המצרכים מה-DTO, לאחר שמוחק את כל הישנים הקיימים.
     */
    public void saveIngredientsFromDto(Long recipeId, List<RecipeIngredientFormDTO> dtos) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new IllegalArgumentException("מתכון לא נמצא"));

        // מחיקת כל הרכיבים הישנים של המתכון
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
     * שליפת כל המצרכים של מתכון מסוים
     */

    public List<RecipeIngredient> getIngredientsByRecipeId(Long recipeId) {
        return recipeIngredientRepository.findByRecipeId(recipeId);
    }



    public List<RecipeIngredientDto> findByRecipeId(Long recipeId) {
        return recipeIngredientRepository.findByRecipeId(recipeId).stream()
                .map(ri -> new RecipeIngredientDto(
                        ri.getIngredient().getId(),
                        ri.getIngredient().getName(),
                        ri.getQuantity(),
                        ri.getIngredient().getUnit().getDisplayName().toString()))
                .toList();
    }


    /**
     * מחיקה של כל המצרכים למתכון מסוים
     */
    public void deleteAllByRecipeId(Long recipeId) {
        recipeIngredientRepository.deleteByRecipeId(recipeId);
    }

    /**
     * בדיקה אם מתכון כבר מכיל מצרך מסוים
     */

    public boolean hasIngredient(Long recipeId, Long ingredientId) {
        return recipeIngredientRepository.existsByRecipeIdAndIngredientId(recipeId, ingredientId);
    }
}
