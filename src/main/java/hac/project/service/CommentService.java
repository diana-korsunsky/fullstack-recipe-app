package hac.project.service;
import hac.project.model.Comment;
import hac.project.repo.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor

public class CommentService {

    private final CommentRepository commentRepository;


    public void saveComment(Comment comment) {
        commentRepository.save(comment);
    }

    public void approveComment(Long id) {
        commentRepository.findById(id).ifPresent(comment -> {
            comment.setApproved(true);
            commentRepository.save(comment);
        });
    }

    public void toggleFavorite(Long id) {
        commentRepository.findById(id).ifPresent(comment -> {
            comment.setFavorite(!Boolean.TRUE.equals(comment.getFavorite()));
            commentRepository.save(comment);
        });
    }


    public void softDelete(Long id) {
        commentRepository.findById(id).ifPresent(comment -> {
            comment.setDeleted(true);
            commentRepository.save(comment);
        });
    }

    public List<Comment> getPendingComments() {
        return commentRepository.findAll().stream()
                .filter(comment -> Boolean.FALSE.equals(comment.getApproved()) &&
                        Boolean.FALSE.equals(comment.getDeleted()))
                .toList();
    }

    private Comment getByIdOrThrow(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found with id: " + id));
    }

    public List<Comment> getApprovedCommentsByRecipe(Long recipeId) {
        return commentRepository.findByRecipeId(recipeId).stream()
                .filter(comment -> Boolean.TRUE.equals(comment.getApproved()) &&
                        Boolean.FALSE.equals(comment.getDeleted()))
                .sorted(Comparator.comparing(Comment::getCreatedAt).reversed())
                .toList();
    }

}
