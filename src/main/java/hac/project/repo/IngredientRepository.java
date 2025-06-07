package hac.project.repo;

import hac.project.enums.IngredientCategory;
import hac.project.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    Optional<Ingredient> findByName(String name);
    boolean existsByName(String name);

    List<Ingredient> findByCategory(IngredientCategory category);
}
