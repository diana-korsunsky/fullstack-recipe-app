package hac.project.service;
import hac.project.dto.GetCommentDto;
import hac.project.enums.CommentStatus;
import hac.project.model.Comment;
import hac.project.model.UserInfo;
import hac.project.repo.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for managing comments and their interactions,
 * including approval, deletion, editing, and admin replies.
 */
@Service
@RequiredArgsConstructor
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserInfoService userInfoService;

    /**
     * Returns a list of approved and non-deleted comments for a given recipe,
     * mapped as DTOs, including one admin reply if exists.
     *
     * @param recipeId the ID of the recipe
     * @param userId   the ID of the current user (to determine ownership)
     * @return list of approved comment DTOs
     */
    public List<GetCommentDto> findApprovedDtoByRecipeId(Long recipeId, Long userId) {
        List<Comment> comments = commentRepository.findByRecipeIdAndApprovedTrueAndDeletedFalseOrderByCreatedAtDesc(recipeId);
        return comments.stream()
                .filter(comment -> comment.getParent() == null)
                .map(comment -> mapToDto(comment, userId))
                .collect(Collectors.toList());
    }

    /**
     * Maps a Comment entity to a DTO with optional user ownership flag and admin reply included.
     */
    private GetCommentDto mapToDto(Comment comment, Long currentUserId) {
        GetCommentDto adminReplyDto = comment.getReplies().stream()
                .filter(r -> !r.getDeleted() && r.getApproved() && r.getAdminReply())
                .findFirst()
                .map(r -> mapToDto(r, currentUserId))
                .orElse(null);

        long userIdLong = currentUserId != null ? currentUserId : -1;

        CommentStatus status;
        if (Boolean.TRUE.equals(comment.getDeleted())) {
            status = CommentStatus.DELETED;
        } else if (Boolean.TRUE.equals(comment.getApproved())) {
            status = CommentStatus.APPROVED;
        } else {
            status = CommentStatus.PENDING;
        }

        return new GetCommentDto(
                comment.getId(),
                comment.getDescription(),
                comment.getUser().getUserName(),
                comment.getCreatedAt(),
                comment.getUser().getId() == userIdLong,
                Boolean.TRUE.equals(comment.getFavorite()),
                adminReplyDto,
                comment.getRecipe().getId(),
                comment.getRecipe().getName(),
                status
        );
    }

    /**
     * Updates the text of a comment.
     */
    public boolean updateCommentText(Long id, String newText) {
        Optional<Comment> optional = commentRepository.findById(id);
        if (optional.isPresent()) {
            Comment comment = optional.get();
            comment.setDescription(newText);
            commentRepository.save(comment);
            return true;
        }
        return false;
    }

    /**
     * Retrieves a comment by ID as a DTO if it's not soft-deleted.
     */
    public GetCommentDto getCommentDtoById(Long id) {
        Comment comment = commentRepository.findById(id)
                .filter(c -> !c.getDeleted())
                .orElse(null);
        if (comment == null) return null;
        return mapToDto(comment, id);
    }

    /**
     * Saves a comment entity.
     */
    public void saveComment(Comment comment) {
        commentRepository.save(comment);
    }

    /**
     * Marks a comment as approved.
     */
    @Transactional
    public void approveComment(Long id) {
        commentRepository.findById(id).ifPresent(comment -> {
            comment.setApproved(true);
            commentRepository.save(comment);
        });
    }

    /**
     * Toggles the "favorite" flag on a comment.
     */
    @Transactional
    public void toggleFavorite(Long id) {
        commentRepository.findById(id).ifPresent(comment -> {
            comment.setFavorite(!Boolean.TRUE.equals(comment.getFavorite()));
            commentRepository.save(comment);
        });
    }

    /**
     * Soft-deletes a comment.
     */
    @Transactional
    public void softDelete(Long id) {
        commentRepository.findById(id).ifPresent(comment -> {
            comment.setDeleted(true);
            commentRepository.save(comment);
        });
    }

    /**
     * Cancels soft-deletion of a comment.
     */
    @Transactional
    public void disSoftDelete(Long id) {
        commentRepository.findById(id).ifPresent(comment -> {
            comment.setDeleted(false);
            commentRepository.save(comment);
        });
    }

    /**
     * Internal helper to get a comment by ID or throw exception.
     */
    private Comment getByIdOrThrow(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found with id: " + id));
    }

    /**
     * Deletes a comment (soft-delete) if it belongs to the given user.
     */
    @Transactional
    public boolean deleteCommentIfOwned(Long commentId, Long userId) {
        long userIdLong = userId;
        return commentRepository.findById(commentId)
                .filter(comment -> comment.getUser().getId() == userIdLong)
                .map(comment -> {
                    comment.setDeleted(true);
                    commentRepository.save(comment);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Allows user to edit their own comment and resets approval.
     */
    @Transactional
    public void editCommentIfOwned(Long commentId, Long userId, String newDescription) {
        Comment comment = getByIdOrThrow(commentId);
        if (!Objects.equals(comment.getUser().getId(), userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "אין הרשאה לערוך תגובה זו");
        }
        comment.setDescription(newDescription);
        comment.setUpdatedAt(LocalDateTime.now());
        comment.setApproved(false);
    }

    /**
     * Permanently deletes a comment that was soft-deleted.
     */
    @Transactional
    public boolean hardDeleteIfSoftDeleted(Long commentId) {
        return commentRepository.findById(commentId)
                .filter(Comment::getDeleted)
                .map(comment -> {
                    commentRepository.delete(comment);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Returns the number of comments pending approval.
     */
    public long countPendingComments() {
        return commentRepository.countByApprovedFalseAndDeletedFalse();
    }

    /**
     * Deletes an admin reply comment permanently.
     */
    @Transactional
    public boolean hardDeleteAdminComment(Long commentId) {
        return commentRepository.findById(commentId)
                .filter(Comment::getAdminReply)
                .map(comment -> {
                    commentRepository.delete(comment);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Returns all approved top-level comments as DTOs.
     */
    public List<GetCommentDto> getApprovedCommentDtos() {
        return commentRepository.findAll().stream()
                .filter(c -> Boolean.TRUE.equals(c.getApproved()) && Boolean.FALSE.equals(c.getDeleted()) && c.getParent() == null)
                .map(c -> mapToDto(c, null))
                .toList();
    }

    /**
     * Returns all pending comments as DTOs.
     */
    public List<GetCommentDto> getPendingCommentDtos() {
        return commentRepository.findAll().stream()
                .filter(c -> Boolean.FALSE.equals(c.getApproved()) && Boolean.FALSE.equals(c.getDeleted()))
                .map(c -> mapToDto(c, null))
                .toList();
    }

    /**
     * Returns all deleted comments as DTOs.
     */
    public List<GetCommentDto> getDeletedCommentDtos() {
        return commentRepository.findAll().stream()
                .filter(c -> Boolean.TRUE.equals(c.getDeleted()))
                .map(c -> mapToDto(c, null))
                .toList();
    }

    /**
     * Returns all comments for a given recipe, mapped as DTOs.
     */
    public List<GetCommentDto> getCommentDtosByRecipe(Long recipeId) {
        return commentRepository.findByRecipeId(recipeId).stream()
                .filter(c -> c.getParent() == null)
                .map(c -> mapToDto(c, null))
                .toList();
    }

    /**
     * Returns all comments written by a given user, mapped as DTOs.
     */
    public List<GetCommentDto> getCommentDtosByUser(Long userId) {
        return commentRepository.findByUserId(userId).stream()
                .filter(c -> c.getParent() == null)
                .map(c -> mapToDto(c, userId))
                .toList();
    }

    /**
     * Creates an approved admin reply to a given parent comment.
     */
    @Transactional
    public void replyAsAdmin(Long parentId, String description, String adminUsername) {
        UserInfo admin = userInfoService.findByUserName(adminUsername);
        Comment parent = getByIdOrThrow(parentId);

        Comment reply = new Comment();
        reply.setDescription(description);
        reply.setUser(admin);
        reply.setRecipe(parent.getRecipe());
        reply.setParent(parent);
        reply.setAdminReply(true);
        reply.setApproved(true);

        commentRepository.save(reply);
    }
}
