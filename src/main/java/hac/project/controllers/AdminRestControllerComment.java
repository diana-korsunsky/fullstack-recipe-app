package hac.project.controllers;

import hac.project.dto.AdminReplyDto;
import hac.project.dto.GetCommentDto;
import hac.project.dto.IdRequestDto;
import hac.project.dto.NamesDto;
import hac.project.service.CommentService;
import hac.project.service.RecipeService;
import hac.project.service.UserInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/api/comments")
public class AdminRestControllerComment {


    @Autowired
    CommentService commentService;

    @GetMapping("/pending")
    public List<GetCommentDto> getPendingComments() {
        return commentService.getPendingCommentDtos();
    }

    @GetMapping("/deleted")
    public List<GetCommentDto> getDeletedComments() {
        return commentService.getDeletedCommentDtos();
    }

    @GetMapping("/byRecipe/{recipeId}")
    public List<GetCommentDto> getCommentsByRecipe(@PathVariable Long recipeId) {
        return commentService.getCommentDtosByRecipe(recipeId);
    }


    @GetMapping("/byUser/{userid}")
    public List<GetCommentDto> getCommentsByUser(@PathVariable Long userid) {
        return commentService.getCommentDtosByUser(userid);
    }


    @GetMapping("/{id}")
    public ResponseEntity<GetCommentDto> getCommentById(@PathVariable Long id) {
        GetCommentDto dto = commentService.getCommentDtoById(id);
        if (dto != null) {
            return ResponseEntity.ok(dto);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateAdminReply(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String description = payload.get("description");
        if (description == null || description.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        boolean updated = commentService.updateCommentText(id, description);
        return updated ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }



    @PostMapping("/reply")
    public ResponseEntity<Void> replyToComment(@RequestBody AdminReplyDto dto, Principal principal) {
        String username = principal.getName();
        commentService.replyAsAdmin(dto.getParentId(), dto.getDescription(), username);
        return ResponseEntity.ok().build();
    }

    @Autowired
    UserInfoService userInfoService;
    @GetMapping("/users")
    public List<NamesDto> getCommentsByUser() {
        return userInfoService.getAllUsersRoleUser().stream()
                .map(r -> new NamesDto(r.getId(), r.getUserName()))
                .collect(Collectors.toList());

    }

    @Autowired
    RecipeService recipeService;
    @GetMapping("/recipes")
    public List<NamesDto> getRecipes() {
        return recipeService.getAllRecipes().stream()
                .map(r -> new NamesDto(r.getId(), r.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/approved")
    public List<GetCommentDto> getCommentsApproved() {
        return commentService.getApprovedCommentDtos();
    }



    @PostMapping("/dis/delete")
    public ResponseEntity<Void> disSoftDelete(@RequestBody IdRequestDto dto) {
        commentService.disSoftDelete(dto.getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/approved")
    public ResponseEntity<Void> approved(@RequestBody IdRequestDto dto) {
        commentService.approveComment(dto.getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reject")
    public ResponseEntity<Void> reject(@RequestBody IdRequestDto dto) {
        commentService.softDelete(dto.getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/favorite")
    public ResponseEntity<Void> toggleFavorite(@RequestBody IdRequestDto dto) {
        commentService.toggleFavorite(dto.getId());
        return ResponseEntity.ok().build();
    }


    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> hardDeleteAdminComment(@PathVariable Long id) {
        boolean success = commentService.hardDeleteAdminComment(id);
        return success
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(404).body("תגובה לא נמצאה או לא במצב של מחיקה רכה");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> hardDelete(@PathVariable Long id) {
        boolean success = commentService.hardDeleteIfSoftDeleted(id);
        return success
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(404).body("תגובה לא נמצאה או לא במצב של מחיקה רכה");
    }
}
