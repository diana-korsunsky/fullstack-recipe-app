package hac.project.controllers.admin;

import hac.project.dto.AdminReplyDto;
import hac.project.dto.GetCommentDto;
import hac.project.dto.IdRequestDto;
import hac.project.dto.NamesDto;
import hac.project.service.CommentService;
import hac.project.service.RecipeService;
import hac.project.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST controller for managing comments in the admin interface.
 * Provides endpoints for viewing, replying, approving, rejecting,
 * deleting, and marking comments as favorite.
 */
@RestController
@RequestMapping("/admin/api/comments")
public class CommentRestController {

    @Autowired
    CommentService commentService;

    @Autowired
    UserInfoService userInfoService;

    @Autowired
    RecipeService recipeService;

    /**
     * Retrieves all pending (not yet approved) comments.
     *
     * @return list of pending comments
     */
    @GetMapping("/pending")
    public List<GetCommentDto> getPendingComments() {
        return commentService.getPendingCommentDtos();
    }

    /**
     * Retrieves all deleted (soft-deleted) comments.
     *
     * @return list of deleted comments
     */
    @GetMapping("/deleted")
    public List<GetCommentDto> getDeletedComments() {
        return commentService.getDeletedCommentDtos();
    }

    /**
     * Retrieves all comments for a specific recipe.
     *
     * @param recipeId the recipe ID
     * @return list of comments for the recipe
     */
    @GetMapping("/byRecipe/{recipeId}")
    public List<GetCommentDto> getCommentsByRecipe(@PathVariable Long recipeId) {
        return commentService.getCommentDtosByRecipe(recipeId);
    }

    /**
     * Retrieves all comments by a specific user.
     *
     * @param userid the user ID
     * @return list of comments by the user
     */
    @GetMapping("/byUser/{userid}")
    public List<GetCommentDto> getCommentsByUser(@PathVariable Long userid) {
        return commentService.getCommentDtosByUser(userid);
    }

    /**
     * Retrieves a specific comment by its ID.
     *
     * @param id the comment ID
     * @return the comment if found, or 404 if not
     */
    @GetMapping("/{id}")
    public ResponseEntity<GetCommentDto> getCommentById(@PathVariable Long id) {
        GetCommentDto dto = commentService.getCommentDtoById(id);
        return (dto != null) ? ResponseEntity.ok(dto) : ResponseEntity.notFound().build();
    }

    /**
     * Updates the admin's reply text for a comment.
     *
     * @param id      the comment ID
     * @param payload a map containing the new description
     * @return 200 if updated, 400 if invalid input, 404 if not found
     */
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateAdminReply(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String description = payload.get("description");
        if (description == null || description.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        boolean updated = commentService.updateCommentText(id, description);
        return updated ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    /**
     * Allows an admin to reply to a comment.
     *
     * @param dto       the reply DTO containing parentId and description
     * @param principal the authenticated admin principal
     * @return 200 OK if reply succeeded
     */
    @PostMapping("/reply")
    public ResponseEntity<Void> replyToComment(@RequestBody AdminReplyDto dto, Principal principal) {
        String username = principal.getName();
        commentService.replyAsAdmin(dto.getParentId(), dto.getDescription(), username);
        return ResponseEntity.ok().build();
    }

    /**
     * Retrieves all users with role USER to filter comments.
     *
     * @return list of user IDs and names
     */
    @GetMapping("/users")
    public List<NamesDto> getCommentsByUser() {
        return userInfoService.getAllUsersRoleUser().stream()
                .map(r -> new NamesDto(r.getId(), r.getUserName()))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all recipes to filter comments by recipe.
     *
     * @return list of recipe IDs and names
     */
    @GetMapping("/recipes")
    public List<NamesDto> getRecipes() {
        return recipeService.getAllRecipes().stream()
                .map(r -> new NamesDto(r.getId(), r.getName()))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all approved comments.
     *
     * @return list of approved comments
     */
    @GetMapping("/approved")
    public List<GetCommentDto> getCommentsApproved() {
        return commentService.getApprovedCommentDtos();
    }

    /**
     * Cancels the soft delete status of a comment.
     *
     * @param dto the ID of the comment
     * @return 200 OK on success
     */
    @PostMapping("/dis/delete")
    public ResponseEntity<Void> disSoftDelete(@RequestBody IdRequestDto dto) {
        commentService.disSoftDelete(dto.getId());
        return ResponseEntity.ok().build();
    }

    /**
     * Approves a comment.
     *
     * @param dto the ID of the comment
     * @return 200 OK on success
     */
    @PostMapping("/approved")
    public ResponseEntity<Void> approved(@RequestBody IdRequestDto dto) {
        commentService.approveComment(dto.getId());
        return ResponseEntity.ok().build();
    }

    /**
     * Rejects (soft-deletes) a comment.
     *
     * @param dto the ID of the comment
     * @return 200 OK on success
     */
    @PostMapping("/reject")
    public ResponseEntity<Void> reject(@RequestBody IdRequestDto dto) {
        commentService.softDelete(dto.getId());
        return ResponseEntity.ok().build();
    }

    /**
     * Toggles the favorite status of a comment.
     *
     * @param dto the ID of the comment
     * @return 200 OK on success
     */
    @PostMapping("/favorite")
    public ResponseEntity<Void> toggleFavorite(@RequestBody IdRequestDto dto) {
        commentService.toggleFavorite(dto.getId());
        return ResponseEntity.ok().build();
    }

    /**
     * Permanently deletes an admin reply comment.
     *
     * @param id the comment ID
     * @return 200 OK if deleted, or 404 if not found or not soft-deleted
     */
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> hardDeleteAdminComment(@PathVariable Long id) {
        boolean success = commentService.hardDeleteAdminComment(id);
        return success
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(404).body("תגובה לא נמצאה או לא במצב של מחיקה רכה");
    }

    /**
     * Permanently deletes a soft-deleted comment.
     *
     * @param id the comment ID
     * @return 200 OK if deleted, or 404 if not found or not soft-deleted
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> hardDelete(@PathVariable Long id) {
        boolean success = commentService.hardDeleteIfSoftDeleted(id);
        return success
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(404).body("תגובה לא נמצאה או לא במצב של מחיקה רכה");
    }
}
