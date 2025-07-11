package hac.project.controllers;
import java.security.Principal;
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

@RestController
@RequestMapping("user/api/comment")

public class UserRestControllerComment
{

    @Autowired
    private RecipeService recipeService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private UserInfoService userInfoService;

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

    // שליפת המשתמש המחובר
    UserInfo user = userInfoService.findByUsername(principal.getName());
    if (user == null) {
        return ResponseEntity.status(401).body(Map.of("error", "משתמש לא נמצא"));
    }

    // שליפת המתכון
    Recipe recipe = recipeService.getRecipeById(dto.getRecipeId());

    // יצירת תגובה חדשה
    Comment comment = new Comment();
    comment.setDescription(dto.getDescription());
    comment.setRecipe(recipe);
    comment.setUser(user);
    comment.setApproved(false); // כל תגובה ממתינה לאישור
    comment.setDeleted(false);
    comment.setFavorite(false); // אם תרצה להפעיל לייקים בעתיד

    commentService.saveComment(comment);

    return ResponseEntity.ok().build();
}



//    await window.apiCall(`/user/api/comment`, "PUT", {
//    commentId: comment.commentId,
//            description: textarea.value.trim()
//});

    @PutMapping ()
    public ResponseEntity<?> editComment(@Valid @RequestBody GetCommentDto dto,
                                         BindingResult bindingResult,
                                         Principal principal) {

        UserInfo user = userInfoService.findByUsername(principal.getName());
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

        commentService.editCommentIfOwned(dto.getCommentId(),user.getId(),dto.getDescription());
            return ResponseEntity.ok().build();
    }


    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id, Principal principal) {
        UserInfo user = userInfoService.findByUsername(principal.getName());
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

    @GetMapping("/all/{id}")
    public ResponseEntity<?> getAllComments(@PathVariable Long id, Principal principal) {
        recipeService.isValidRecipe(id);


        UserInfo user = userInfoService.findByUsername(principal.getName());
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "משתמש לא נמצא"));
        }

        // ← מקבל את שם המשתמש המחובר
        List<GetCommentDto> comments = commentService.findApprovedDtoByRecipeId(id, user.getId());

        return ResponseEntity.ok(comments);
    }






}