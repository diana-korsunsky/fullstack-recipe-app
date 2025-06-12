package hac.project.repo;

import hac.project.model.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {

    @Modifying
    @Transactional
    @Query("DELETE FROM RecipeIngredient ri WHERE ri.recipe.id = :recipeId")
    void deleteByRecipeId(@Param("recipeId") Long recipeId);

    // שליפת כל הרכיבים למתכון מסוים
    List<RecipeIngredient> findByRecipeId(Long recipeId);


    // בדיקה אם מצרך כבר משויך למתכון
    boolean existsByRecipeIdAndIngredientId(Long recipeId, Long ingredientId);
}
