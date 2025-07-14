package hac.project.controllers.user;

import java.security.Principal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import hac.project.dto.CommentDto;
import hac.project.dto.GetCommentDto;
import hac.project.model.Comment;
import hac.project.model.Recipe;
import hac.project.model.UserInfo;
import hac.project.service.CommentService;
import hac.project.service.RecipeService;
import hac.project.service.UserInfoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for handling user actions related to recipe comments.
 * Allows adding, editing, deleting, and retrieving approved comments for a recipe.
 */
@RestController("UserCommentRestController")
@RequestMapping("user/api/comment")
public class CommentRestController {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserInfoService userInfoService;

    /**
     * Adds a new comment to a recipe by an authenticated user.
     * The comment is saved in unapproved state until admin approval.
     *
     * @param dto the comment DTO containing description and recipe ID
     * @param bindingResult validation result
     * @param principal the authenticated user
     * @return HTTP 200 OK on success or 400/401 with error messages
     */
    @PostMapping("/add")
    public ResponseEntity<?> addComment(@Valid @RequestBody CommentDto dto,
                                        BindingResult bindingResult,
                                        Principal principal) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = bindingResult.getFieldErrors().stream()
                    .collect(Collectors.toMap(
                            e -> e.getField(),
                            e -> e.getDefaultMessage()
                    ));
            return ResponseEntity.badRequest().body(errors);
        }

        UserInfo user = userInfoService.findByUserName(principal.getName());
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "משתמש לא נמצא"));
        }

        Recipe recipe = recipeService.getRecipeById(dto.getRecipeId());

        Comment comment = new Comment();
        comment.setDescription(dto.getDescription());
        comment.setRecipe(recipe);
        comment.setUser(user);
        comment.setApproved(false);
        comment.setDeleted(false);
        comment.setFavorite(false);

        commentService.saveComment(comment);

        return ResponseEntity.ok().build();
    }

    /**
     * Edits a comment's description if it belongs to the authenticated user.
     *
     * @param dto the comment DTO with comment ID and new description
     * @param bindingResult validation result
     * @param principal the authenticated user
     * @return HTTP 200 OK on success, or 400/401 with validation errors
     */
    @PutMapping
    public ResponseEntity<?> editComment(@Valid @RequestBody GetCommentDto dto,
                                         BindingResult bindingResult,
                                         Principal principal) {

        UserInfo user = userInfoService.findByUserName(principal.getName());
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "משתמש לא נמצא"));
        }

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = bindingResult.getFieldErrors().stream()
                    .collect(Collectors.toMap(
                            e -> e.getField(),
                            e -> e.getDefaultMessage()
                    ));
            return ResponseEntity.badRequest().body(errors);
        }

        commentService.editCommentIfOwned(dto.getCommentId(), user.getId(), dto.getDescription());
        return ResponseEntity.ok().build();
    }

    /**
     * Deletes a comment by ID if it belongs to the authenticated user.
     *
     * @param id the ID of the comment to delete
     * @param principal the authenticated user
     * @return HTTP 200 if deleted, 403 if not authorized, or 401 if not authenticated
     */
    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id, Principal principal) {
        UserInfo user = userInfoService.findByUserName(principal.getName());
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "משתמש לא נמצא"));
        }

        boolean deleted = commentService.deleteCommentIfOwned(id, user.getId());

        if (deleted) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(403).body(Map.of("error", "אין הרשאה למחוק את התגובה"));
        }
    }

    /**
     * Retrieves all approved comments for a specific recipe.
     * If the user is authenticated, comments are customized for that user.
     *
     * @param id the ID of the recipe
     * @param principal the authenticated user
     * @return list of approved comments as DTOs
     */
    @GetMapping("/all/{id}")
    public ResponseEntity<?> getAllComments(@PathVariable Long id, Principal principal) {
        recipeService.isValidRecipe(id);

        UserInfo user = userInfoService.findByUserName(principal.getName());
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "משתמש לא נמצא"));
        }

        List<GetCommentDto> comments = commentService.findApprovedDtoByRecipeId(id, user.getId());

        comments.sort(Comparator.comparing(GetCommentDto::isFavorite).reversed());

        return ResponseEntity.ok(comments);
    }
}
