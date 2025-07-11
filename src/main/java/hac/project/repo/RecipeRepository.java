package hac.project.repo;
import hac.project.enums.RecipeMainCategory;
import hac.project.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    boolean existsByName(String Name);

    List<Recipe> findByNameContainingIgnoreCase(String name);

    List<Recipe> findByCategory(RecipeMainCategory mainCategories);


}


