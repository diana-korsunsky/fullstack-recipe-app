package hac.project.repo;

import hac.project.model.Recipe;
import hac.project.model.RecipeRating;
import hac.project.model.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


import hac.project.model.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository

public interface RecipeRatingRepository extends JpaRepository<RecipeRating, Long> {

    List<RecipeRating> findAllByRecipe(Recipe recipe);

    Optional<RecipeRating> findByUserAndRecipe(UserInfo user, Recipe recipe);

    long countByRecipe(Recipe recipe);

    @Query("SELECT AVG(r.rating) FROM RecipeRating r WHERE r.recipe.id = :recipeId")
    Double averageRatingByRecipeId(@Param("recipeId") Long recipeId);

}

