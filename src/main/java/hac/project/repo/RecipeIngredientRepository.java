package hac.project.repo;

import hac.project.model.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {

    // שליפת כל הרכיבים למתכון מסוים
    List<RecipeIngredient> findByRecipeId(Long recipeId);

    // מחיקת כל הרכיבים הקיימים למתכון (לפני עדכון)
    void deleteByRecipeId(Long recipeId);

    // בדיקה אם מצרך כבר משויך למתכון
    boolean existsByRecipeIdAndIngredientId(Long recipeId, Long ingredientId);
}
