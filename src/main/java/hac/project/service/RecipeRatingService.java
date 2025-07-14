package hac.project.service;

import hac.project.model.Recipe;
import hac.project.model.RecipeRating;
import hac.project.model.UserInfo;
import hac.project.repo.RecipeRatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class responsible for managing recipe ratings by users.
 */
@Service
public class RecipeRatingService {

    @Autowired
    private RecipeRatingRepository ratingRepository;

    /**
     * Returns a map of recipe IDs to their average ratings for a given collection of recipes.
     *
     * @param recipes the collection of Recipe objects to calculate averages for
     * @return a map where the key is the recipe ID and the value is the average rating
     */
    public Map<Long, Double> getAverageRatingsForRecipes(Collection<Recipe> recipes) {
        if (recipes == null || recipes.isEmpty()) return Map.of();

        List<Long> ids = recipes.stream()
                .map(Recipe::getId)
                .toList();

        List<Object[]> results = ratingRepository.findAverageRatingsForRecipeIds(ids);

        Map<Long, Double> averages = new HashMap<>();
        for (Object[] row : results) {
            Long recipeId = (Long) row[0];
            Double avgRating = (Double) row[1];
            averages.put(recipeId, avgRating);
        }

        return averages;
    }

    /**
     * Returns a list of all recipes with their average ratings.
     *
     * @return list of Object[] where each row contains recipe ID and average rating
     */
    public List<Object[]> findAverageRatingsForAllRecipes() {
        return ratingRepository.findAverageRatingsForAllRecipes();
    }

    /**
     * Adds or updates a rating given by a user for a specific recipe.
     * If the user already rated the recipe, the rating is updated.
     * Otherwise, a new rating is created.
     *
     * @param user the user who is rating
     * @param recipe the recipe being rated
     * @param rating the rating value (usually between 1 and 5)
     */
    @Transactional
    public void addOrUpdateRating(UserInfo user, Recipe recipe, int rating) {
        RecipeRating existing = ratingRepository.findByUserAndRecipe(user, recipe).orElse(null);

        if (existing != null) {
            existing.setRating(rating);
            ratingRepository.save(existing);
        } else {
            RecipeRating newRating = new RecipeRating();
            newRating.setUser(user);
            newRating.setRecipe(recipe);
            newRating.setRating(rating);
            ratingRepository.save(newRating);
        }
    }

    /**
     * Calculates the average rating for a given recipe.
     *
     * @param recipe the recipe to calculate the average rating for
     * @return the average rating as a double (0.0 if no ratings exist)
     */
    public double getAverageRating(Recipe recipe) {
        List<RecipeRating> ratings = ratingRepository.findAllByRecipe(recipe);

        return ratings.stream()
                .mapToInt(RecipeRating::getRating)
                .average()
                .orElse(0.0);
    }

    /**
     * Retrieves the rating given by a specific user for a specific recipe, if exists.
     *
     * @param user the user who rated the recipe
     * @param recipe the recipe being rated
     * @return the rating value as Integer, or null if no rating exists
     */
    public Integer getUserRatingForRecipe(UserInfo user, Recipe recipe) {
        return ratingRepository.findByUserAndRecipe(user, recipe)
                .map(RecipeRating::getRating)
                .orElse(null);
    }
}
