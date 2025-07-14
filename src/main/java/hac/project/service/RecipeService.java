package hac.project.service;

import hac.project.enums.RecipeMainCategory;
import hac.project.model.Recipe;
import hac.project.repo.RecipeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * Service class for managing recipes, including searching, saving, deleting, and retrieving top-rated recipes.
 */
@Service
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RecipeRatingService ratingService;

    /**
     * Finds recipes by name (case insensitive) and category.
     *
     * @param name the name or part of the name of the recipe
     * @param category the main category of the recipe
     * @return list of matching recipes
     */
    public List<Recipe> findByNameContainingIgnoreCaseAndCategory(String name, RecipeMainCategory category) {
        return recipeRepository.findByNameContainingIgnoreCaseAndCategory(name, category);
    }

    /**
     * Retrieves recipes by a list of IDs, with associated ratings.
     *
     * @param ids set of recipe IDs
     * @return list of recipes
     */
    public List<Recipe> getByIdsWithRatings(Set<Long> ids) {
        return recipeRepository.findByIdInWithRatings(new ArrayList<>(ids));
    }

    /**
     * Returns all recipes including their ratings and creator users.
     *
     * @return list of all recipes
     */
    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAllWithRatingsAndUsers();
    }

    /**
     * Retrieves a specific recipe by its ID, including ratings and users.
     *
     * @param id recipe ID
     * @return the recipe
     */
    public Recipe getRecipeById(Long id) {
        return recipeRepository.findByIdWithRatingsAndUsers(id)
                .orElseThrow(() -> new EntityNotFoundException("המתכון עם מזהה " + id + " לא נמצא"));
    }

    /**
     * Returns the top-rated recipes based on average user ratings, limited to a specified number.
     *
     * @param limit the maximum number of top-rated recipes to return
     * @return list of top-rated recipes
     */

    public List<Recipe> getTopRatedRecipes(int limit) {
        List<Recipe> recipes = recipeRepository.findAllWithRatingsAndUsers();

        Map<Long, Double> avgRatingsMap = ratingService.findAverageRatingsForAllRecipes().stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> row[1] != null ? (Double) row[1] : 0.0
                ));

        return recipes.stream()
                .filter(r -> avgRatingsMap.containsKey(r.getId()))
                .sorted((r1, r2) -> Double.compare(
                        avgRatingsMap.getOrDefault(r2.getId(), 0.0),
                        avgRatingsMap.getOrDefault(r1.getId(), 0.0)
                ))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Finds recipes by name (case insensitive).
     *
     * @param name the name or part of the name of the recipe
     * @return list of matching recipes
     */
    public List<Recipe> findByNameContainingIgnoreCase(String name) {
        return recipeRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Validates if a recipe with the given ID exists.
     *
     * @param id the recipe ID
     * @return true if exists, otherwise throws 404
     */
    public boolean isValidRecipe(long id) {
        if (recipeRepository.existsById(id)) {
            return true;
        }
        throw new ResponseStatusException(NOT_FOUND, "המתכון לא נמצא");
    }

    /**
     * Retrieves all recipes belonging to a specific main category.
     *
     * @param mainCategory the main category
     * @return list of recipes in the category
     */
    public List<Recipe> getRecipesByMainCategory(RecipeMainCategory mainCategory) {
        return recipeRepository.findByCategory(mainCategory);
    }

    /**
     * Soft deletes a recipe by setting its 'deleted' flag to true.
     *
     * @param id recipe ID
     */
    @Transactional
    public void deleteById(Long id) {
        Recipe recipe = recipeRepository.findByIdWithRatingsAndUsers(id)
                .orElseThrow(() -> new EntityNotFoundException("Recipe not found"));
        recipe.setDeleted(true);
        recipeRepository.save(recipe);
    }

    /**
     * Checks if a recipe name does not already exist in the system.
     *
     * @param name recipe name
     * @return true if name is unique
     */
    public boolean validateRecipeNameNotExists(String name) {
        return !recipeRepository.existsByName(name);
    }

    /**
     * Saves a recipe to the repository. Throws an exception if something goes wrong.
     *
     * @param recipe the recipe to save
     * @return the saved recipe
     */
    public Recipe saveRecipe(Recipe recipe) {
        try {
            Recipe saved = recipeRepository.save(recipe);
            if (saved != null && saved.getId() > 0) {
                return saved;
            } else {
                throw new IllegalStateException("המתכון לא נשמר כראוי במערכת.");
            }
        } catch (Exception e) {
            throw new RuntimeException("אירעה שגיאה בעת שמירת המתכון: " + e.getMessage(), e);
        }
    }
}
