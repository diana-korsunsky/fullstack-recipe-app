package hac.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Data Transfer Object (DTO) for submitting a comment on a recipe.
 * Used to validate and transfer user input before saving or processing the comment.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CommentDto {

    /**
     * The ID of the recipe to which the comment belongs.
     * This field is required and cannot be null.
     */
    @NotNull
    private Long recipeId;

    /**
     * The textual content of the comment.
     * This field must not be blank and must not exceed 250 characters.
     * <p>
     * Validation constraints:
     * - @NotBlank ensures the description is not null, empty, or whitespace only.
     * - @Size ensures the comment does not exceed 250 characters.
     * </p>
     */
    @NotBlank(message = "אין לשלוח הודעה ריקה מתוכן") // "Message content must not be empty"
    @Size(max = 250, message = "חרגת מהגודל המקסימלי של 250 תויים") // "Exceeded the maximum length of 250 characters"
    private String description;
}
