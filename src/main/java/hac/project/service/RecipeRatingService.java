package hac.project.service;

import hac.project.model.Recipe;
import hac.project.model.RecipeRating;
import hac.project.model.UserInfo;
import hac.project.repo.RecipeRatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecipeRatingService {

    @Autowired
    private RecipeRatingRepository ratingRepository;

    /**
     * מוסיף או מעדכן דירוג עבור משתמש ומתכון מסוים.
     */
    public void addOrUpdateRating(UserInfo user, Recipe recipe, int rating) {
        // בודק אם המשתמש כבר דירג את המתכון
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
     * מחשב את ממוצע הדירוגים למתכון.
     */
    public double getAverageRating(Recipe recipe) {
        List<RecipeRating> ratings = ratingRepository.findAllByRecipe(recipe);

        return ratings.stream()
                .mapToInt(RecipeRating::getRating)
                .average()
                .orElse(0.0); // אם אין דירוגים, מחזיר 0
    }

    /**
     * מחזיר את הדירוג של מתכון ע"י משתמש (אם קיים)
     */
    public Integer getUserRatingForRecipe(UserInfo user, Recipe recipe) {
        return ratingRepository.findByUserAndRecipe(user, recipe)
                .map(RecipeRating::getRating)
                .orElse(null);
    }
}
