package hac.project.repo;

import hac.project.enums.RecipeMainCategory;
import hac.project.model.Recipe;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    boolean existsByName(String name);

    @EntityGraph(attributePaths = {"ratings", "ratings.user"})
    @Query("SELECT r FROM Recipe r")
    List<Recipe> findAllWithRatingsAndUsers();

    @EntityGraph(attributePaths = {"ratings", "ratings.user"})
    @Query("SELECT r FROM Recipe r WHERE r.id = :id")
    Optional<Recipe> findByIdWithRatingsAndUsers(Long id);

    @EntityGraph(attributePaths = {"ratings", "ratings.user"})
    List<Recipe> findByNameContainingIgnoreCase(String name);

    @EntityGraph(attributePaths = {"ratings", "ratings.user"})
    List<Recipe> findByCategory(RecipeMainCategory mainCategories);

    @EntityGraph(attributePaths = {"ratings", "ratings.user"})
    List<Recipe> findByNameContainingIgnoreCaseAndCategory(String name, RecipeMainCategory category);

    @EntityGraph(attributePaths = {"ratings", "ratings.user"})
    @Query("SELECT r FROM Recipe r WHERE r.id IN :ids")
    List<Recipe> findByIdInWithRatings(List<Long> ids);


}
