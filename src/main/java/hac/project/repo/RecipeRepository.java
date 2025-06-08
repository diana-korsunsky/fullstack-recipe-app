package hac.project.repo;
import hac.project.enums.RecipeSubCategory;
import hac.project.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    boolean existsByName(String Name);
    List<Recipe> findByCategory(RecipeSubCategory category);
}


