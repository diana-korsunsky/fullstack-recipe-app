package hac.project.service;

import hac.project.enums.RecipeMainCategory;
import hac.project.model.Recipe;
import hac.project.repo.RecipeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class RecipeService {
    @Autowired
    private RecipeRepository recipeRepository;


    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll();
    }

    public Recipe getRecipeById(Long id) {
        return recipeRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("המתכון עם מזהה " + id + " לא נמצא"));
    }


    @Autowired
    private RecipeRatingService ratingService;

    /**
     * מחזיר את המתכונים עם הדירוגים הממוצעים הגבוהים ביותר (עד למספר מוגבל).
     */
    public List<Recipe> getTopRatedRecipes(int limit) {
        return recipeRepository.findAll().stream()
                .filter(r -> r.getRatings() != null && !r.getRatings().isEmpty())
                .sorted((r1, r2) -> {
                    double avg1 = ratingService.getAverageRating(r1);
                    double avg2 = ratingService.getAverageRating(r2);
                    return Double.compare(avg2, avg1); // גבוהים קודם
                })
                .limit(limit)
                .collect(Collectors.toList());
    }


    public List<Recipe> findByNameContainingIgnoreCase(String name) {
        return recipeRepository.findByNameContainingIgnoreCase(name);
    }

    public boolean isValidRecipe(long id) {
        if (recipeRepository.existsById(id)) {
            return true;
        }
        throw new ResponseStatusException(NOT_FOUND, "המתכון לא נמצא");
    }


    public List<Recipe> getRecipesByMainCategory(RecipeMainCategory mainCategory) {
        return recipeRepository.findByCategory(mainCategory);
    }




    @Transactional
    public void deleteById(Long id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Recipe not found"));

        recipe.setDeleted(true);
        recipeRepository.save(recipe);
    }


    public boolean validateRecipeNameNotExists(String name) {
        return !recipeRepository.existsByName(name);
    }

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
