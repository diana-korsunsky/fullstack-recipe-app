package hac.project.repo;

import java.util.List;
import hac.project.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByRecipeId(Long recipeId);

    List<Comment> findByUserId(Long userId);

    List<Comment> findByRecipeIdAndUserId(Long recipeId, Long userId);

    void deleteByRecipeId(Long recipeId);

    void deleteByUserId(Long userId);

    void deleteByRecipeIdAndUserId(Long recipeId, Long userId);

    List<Comment> findByRecipeIdAndApprovedTrueOrderByCreatedAtDesc(Long recipeId);

    List<Comment> findByRecipeIdAndApprovedTrueAndDeletedFalseOrderByCreatedAtDesc(Long recipeId);

    long countByApprovedFalseAndDeletedFalse();

    void deleteById(Long id);

    @Modifying
    @Transactional
    @Query("UPDATE Comment c SET c.deleted = true WHERE c.recipe.id = :recipeId")
    void softDeleteByRecipeId(@Param("recipeId") Long recipeId);
}
